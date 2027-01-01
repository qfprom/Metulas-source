// Room boundary ("Guardian"): floor level, drawing, painting, splicing, proximity and fade.
#include "part2_common.h"
#include "guard_state.h"

// @0018f1b8 = std::mutex::lock, @0018f1e4 = std::mutex::unlock (libc++).

static float signedArea(const std::vector<Vec2>& p) {        // shoelace formula, sign is kept
    float a = 0.0f;
    size_t n = p.size();
    for (size_t i = 0; i < n; ++i) {
        const Vec2& b = p[i == n - 1 ? 0 : i + 1];
        a = a + -(b.x * p[i].y) + b.y * p[i].x;
    }
    return n ? a * 0.5f : 0.0f;
}

static bool insidePolygon(const std::vector<Vec2>& p, float x, float z) {   // even-odd rule
    bool in = false;
    size_t n = p.size(), j = n - 1;
    for (size_t i = 0; i < n; j = i++) {
        if ((p[j].y <= z) == (z < p[i].y) &&
            x < p[i].x + ((z - p[i].y) * (p[j].x - p[i].x)) / (p[j].y - p[i].y))
            in = !in;
    }
    return in;
}

static float distToSegment(float x, float z, Vec2 a, Vec2 b) {
    float dx = b.x - a.x, dz = b.y - a.y, len2 = dz * dz + dx * dx, t = 0.0f;
    if (len2 > 1e-9f) t = std::fmax(std::fmin(((z - a.y) * dz + dx * (x - a.x)) / len2, 1.0f), 0.0f);
    return hypotf((x - a.x) - t * dx, (z - a.y) - t * dz);
}

// Distance to the boundary line, positive inside, negative outside; -1e9 without a polygon.
static float signedDistance(const std::vector<Vec2>& p, float x, float z) {
    if (p.empty()) return -1e9f;
    float best = 1e9f;
    for (size_t i = 0; i < p.size(); ++i) {
        float d = distToSegment(x, z, p[i], p[i == p.size() - 1 ? 0 : i + 1]);
        if (d < best) best = d;
    }
    return insidePolygon(p, x, z) ? best : -best;
}

// Paint mode: 240 x 240 cells of 0.05 m, origin = head - 6 m.
static const int   kGrid = 240;
static const float kCell = 0.05f;

// Marching squares over the blurred grid. Returns the largest outline, simplified.
static std::vector<Vec2> traceGrid(const uint8_t* cells) {
    std::vector<float> f(kGrid * kGrid, 0.0f);                // 0x38400 bytes
    for (int y = 1; y <= 238; ++y)
        for (int x = 1; x <= 238; ++x) {
            int s = 0;
            for (int j = -1; j <= 1; ++j)
                for (int i = -1; i <= 1; ++i) s += cells[(y + j) * kGrid + x + i];
            f[y * kGrid + x] = (float)s / 9.0f + -0.5f;
        }
    // The outermost row and column of f stay 0.0 (not > 0, so they count as outside).

    // Edge id: 2 * (y * 240 + x) is the edge (x,y)-(x+1,y); +1 is the edge (x,y)-(x,y+1).
    std::unordered_map<int, int> next;                        // libc++ __hash_table, insert = @00183ebc
    for (int y = 0; y < 239; ++y)
        for (int x = 0; x < 239; ++x) {
            const float* c = &f[y * kGrid + x];
            int code = (c[0] > 0.0f) | (c[1] > 0.0f) << 1 | (c[kGrid + 1] > 0.0f) << 2 | (c[kGrid] > 0.0f) << 3;
            int T = 2 * (y * kGrid + x), L = T + 1, R = T + 3, B = T + 2 * kGrid;
            switch (code) {
                case 1:  next[T] = L; break;
                case 2:  next[R] = T; break;
                case 3:  next[R] = L; break;
                case 4:  next[B] = R; break;
                case 5:  next[T] = L; next[B] = R; break;
                case 6:  next[B] = T; break;
                case 7:  next[B] = L; break;
                case 8:  next[L] = B; break;
                case 9:  next[T] = B; break;
                case 10: next[R] = T; next[L] = B; break;
                case 11: next[R] = B; break;
                case 12: next[L] = R; break;
                case 13: next[T] = R; break;
                case 14: next[L] = T; break;
                default: break;                               // 0 and 15
            }
        }

    std::vector<Vec2> best;
    float bestArea = 0.0f;
    while (!next.empty()) {
        std::vector<Vec2> loop;
        int e = next.begin()->first;
        for (auto it = next.find(e); it != next.end(); it = next.find(e)) {
            int cell = e / 2;
            bool vertical = (e & 1) != 0;
            float a = f[cell];
            float b = f[cell + (vertical ? kGrid : 1)];
            float t = a / (a - b);
            loop.push_back({g_001cf168 + ((vertical ? 0.0f : t) + (float)(cell % kGrid)) * kCell,
                            g_001cf16c + ((vertical ? t : 0.0f) + (float)(e / (2 * kGrid))) * kCell});
            e = it->second;
            next.erase(it);
        }
        float area = std::fabs(signedArea(loop));
        if (bestArea < area) { bestArea = area; best.swap(loop); }
    }
    if (best.size() < 8) return {};
    return fn_00182fac(best);
}

// Cuts the boundary along the drawn stroke and keeps one of the two pieces.
// Needs two crossings of stroke and boundary; otherwise the boundary stays as it is.
static std::vector<Vec2> splice(const std::vector<Vec2>& poly, const std::vector<Vec2>& stroke,
                                float headX, float headZ) {
    size_t n = poly.size();
    if (stroke.size() < 2 || n == 0) return poly;

    int edgeA = -1, edgeB = -1;                               // boundary edge of the first / last crossing
    size_t segA = 0, segB = 0;                                // stroke segment of it
    Vec2 a{0, 0}, b{0, 0};
    for (size_t i = 1; i < stroke.size(); ++i) {
        float sx = stroke[i].x - stroke[i - 1].x, sz = stroke[i].y - stroke[i - 1].y;
        for (size_t j = 0; j < n; ++j) {
            const Vec2& p0 = poly[j];
            const Vec2& p1 = poly[j == n - 1 ? 0 : j + 1];
            float ex = p1.x - p0.x, ez = p1.y - p0.y;
            float det = ex * -sz + ez * sx;
            if (std::fabs(det) < 1e-9f) continue;
            float wz = p0.y - stroke[i - 1].y, wx = p0.x - stroke[i - 1].x;
            float t = (-(wz * ex) + ez * wx) / det;
            if (!(t >= 0.0f && t <= 1.0f)) continue;
            float u = (-(wz * sx) + sz * wx) / det;
            if (!(u >= 0.0f && u <= 1.0f)) continue;
            Vec2 hit{stroke[i - 1].x + t * sx, stroke[i - 1].y + t * sz};
            if (edgeA < 0) {
                edgeA = (int)j; segA = i - 1; a = hit;
            } else if (hypotf(hit.x - a.x, hit.y - a.y) > 0.05f) {
                edgeB = (int)j; segB = i - 1; b = hit;        // the last crossing wins
            }
        }
    }
    if (edgeA < 0 || edgeB < 0) return poly;

    std::vector<Vec2> mid;                                    // stroke points between the crossings
    if (segB != segA) mid.assign(stroke.begin() + segA + 1, stroke.begin() + segB + 1);
    if (edgeA == edgeB) {
        const Vec2& p = poly[edgeB];
        float db = hypotf(p.x - b.x, p.y - b.y), da = hypotf(p.x - a.x, p.y - a.y);
        if (db < da) {
            for (size_t i = 0, k = mid.size(); i + 1 < k; ++i, --k) std::swap(mid[i], mid[k - 1]);
            std::swap(a, b);
        }
    }

    std::vector<Vec2> first{a};                               // a, stroke, b, boundary b -> a
    first.insert(first.end(), mid.begin(), mid.end());        // @001845d0
    first.push_back(b);
    size_t k = (size_t)(edgeB + 1);
    for (size_t c = 0; c < n; ++c) {
        k %= n;
        first.push_back(poly[k]);
        if ((int)k == edgeA) break;
        ++k;
    }
    std::vector<Vec2> second{b};                              // b, stroke reversed, a, boundary a -> b
    second.insert(second.end(), mid.rbegin(), mid.rend());    // @00184948
    second.push_back(a);
    if (edgeA != edgeB) {
        k = (size_t)(edgeA + 1);
        for (size_t c = 0; c < n; ++c) {
            k %= n;
            second.push_back(poly[k]);
            if ((int)k == edgeB) break;
            ++k;
        }
    }
    first = fn_00182fac(first);
    second = fn_00182fac(second);

    bool in1 = first.size() > 2 && insidePolygon(first, headX, headZ);
    bool in2 = second.size() > 2 && insidePolygon(second, headX, headZ);
    if (!in1 && !in2) return poly;
    if (in1 != in2) return in1 ? first : second;
    // Head inside both pieces: a stroke that began inside keeps the larger piece (extend),
    // one that began outside keeps the smaller piece (cut off).
    bool startInside = !poly.empty() && insidePolygon(poly, stroke[0].x, stroke[0].y);
    // The areas are compared WITH their sign in the binary (no fabs at 0016bb88..0016bba0).
    bool smaller = signedArea(first) < signedArea(second);
    return (startInside != smaller) ? first : second;
}

// @001690d4
// Called once per frame by both frame functions (0014a984 and 00156c3c, part 1).
// dt: seconds. head: stage space. headValid: head pose is tracked. hand: pointer hand.
// overUi: the pointer is on a panel, so that triggers do not draw.
// handsValid: hand distances and hand floor contact may be used.
// Returns true while a boundary stroke or paint stroke takes the trigger.
bool fn_001690d4(float dt, float headX, float headY, float headZ, uint8_t headValid, int hand,
                 bool overUi, bool handsValid) {
    std::lock_guard<std::mutex> lock(g_001cf090);
    const int mode = g_001cf0b8;
    g_001cf1f8 += (double)dt;
    g_001cf17c = headValid;
    if (mode == GUARD_OFF) {
        g_001cf184 = 0.0f;
        g_001cf178 = false;
        g_001cf17a = false;
        return false;
    }

    // Stage space -> boundary space: subtract the boundary origin and undo its yaw.
    float s, c;
    sincosf(g_001cf1d8 * -0.5f, &s, &c);
    const Quat toLocal{0.0f, s, 0.0f, c};
    auto local = [&](Vec3 p) { return rotate(toLocal, p - g_001cf1cc); };

    g_001cf1a4[0] = local({headX, headY, headZ});
    g_001cf1c8[0] = headValid & 1;
    for (int h = 0; h < 2; ++h) {
        const HandInput& in = g_001c0628[h];
        g_001cf1c8[1 + h] = handsValid && (in.gripValid || in.aimValid);
        g_001cf1a4[1 + h] = local(in.gripValid ? in.gripPos : in.aimPos);
    }

    // ---- floor level -------------------------------------------------------------------
    if (mode == GUARD_PAINT || mode == GUARD_FLOOR) {
        float stick = g_001c0628[0].stickY;
        if (std::fabs(g_001c0628[1].stickY) > std::fabs(stick)) stick = g_001c0628[1].stickY;
        if (std::fabs(stick) > 0.15f && !overUi && !g_001cf179) {
            g_001cf139 = 0;
            ++g_001cf148;
            g_001cf144 = std::fmax(std::fmin(g_001cf144 + dt * stick * 0.3f, 1.5f), -1.0f);
        }
        // A controller that goes below the floor pushes the floor down (0.035 m below the grip).
        for (int h = 0; h < 2; ++h) {
            if (!g_001c0628[h].gripValid || !g_001cf1c8[1 + h]) continue;
            float y = g_001cf1a4[1 + h].y + -0.035f;
            if (y < g_001cf144 && y > -1.5f) { g_001cf144 = y; ++g_001cf148; }
        }
    }

    // ---- pointer on the floor ----------------------------------------------------------
    g_001cf17b = false;
    const HandInput& in = g_001c0628[hand];
    if (mode >= GUARD_DRAW && mode <= GUARD_PAINT && in.aimValid) {
        Vec3 dir = rotate(mul(toLocal, in.aimQuat), {0.0f, 0.0f, -1.0f});
        if (dir.y < -0.05f) {
            Vec3 o = local(in.aimPos);
            float t = (o.y - g_001cf144) / -dir.y;
            if (g_001cf144 < o.y && t < 7.0f) {
                float k = g_001cf179 ? 1.0f - expf(dt * -22.0f) : 1.0f;
                g_001cf17b = true;
                g_001cf19c.x += k * ((o.x + t * dir.x) - g_001cf19c.x);
                g_001cf19c.y += k * ((o.z + t * dir.z) - g_001cf19c.y);
            }
        }
    }

    const bool pressed = in.trigger > 0.6f;
    bool canDraw = false;
    bool busy = false;

    if (mode != GUARD_PAINT) {
        if (mode == GUARD_DRAW) canDraw = true;
        else if (mode == GUARD_CONFIRM) canDraw = !g_001cf138 && g_001cf108.size() > 2;
        if (!g_001cf150.empty()) { g_001cf150.clear(); g_001cf150.shrink_to_fit(); }
        if (canDraw && pressed && !g_001cf179 && g_001cf17b && !overUi) {
            g_001cf179 = true;                                // begin a stroke
            // A stroke that did not close is continued while there is no boundary yet.
            if (!g_001cf108.empty()) g_001cf120.clear();
            g_001cf120.push_back(g_001cf19c);
            ++g_001cf148;
        }
    } else {
        // ---- paint mode ----------------------------------------------------------------
        if (g_001cf150.empty()) {
            g_001cf168 = g_001cf1a4[0].x + -6.0f;
            g_001cf16c = g_001cf1a4[0].z + -6.0f;
            g_001cf150.assign(kGrid * kGrid, 0);              // 0xe100 bytes
            if (g_001cf108.size() > 2)
                for (int y = 1; y <= 238; ++y)
                    for (int x = 1; x <= 238; ++x)
                        if (insidePolygon(g_001cf108, g_001cf168 + (float)x * kCell, g_001cf16c + (float)y * kCell))
                            g_001cf150[y * kGrid + x] = 1;
        }
        if (!pressed) {
            g_001cf179 = false;
        } else if (g_001cf17b && (g_001cf179 || !overUi)) {
            Vec2 cur = g_001cf19c;
            if (!g_001cf179) { g_001cf170 = cur; g_001cf179 = true; }
            Vec2 last = g_001cf170;
            // Brush: capsule of radius 0.3 m from the last point to the current point.
            int x1 = std::min((int)(((std::fmax(last.x, cur.x) + 0.3f) - g_001cf168) / kCell), 237);
            int y1 = std::min((int)(((std::fmax(last.y, cur.y) + 0.3f) - g_001cf16c) / kCell), 237);
            int x0 = std::max((int)(((std::fmin(last.x, cur.x) + -0.3f) - g_001cf168) / kCell), 1);
            int y0 = std::max((int)(((std::fmin(last.y, cur.y) + -0.3f) - g_001cf16c) / kCell), 1);
            bool changed = false;
            for (int y = y0; y <= y1 + 1; ++y)
                for (int x = x0; x <= x1 + 1; ++x) {
                    uint8_t& cell = g_001cf150[y * kGrid + x];
                    if (cell) continue;
                    float px = g_001cf168 + (float)x * kCell, pz = g_001cf16c + (float)y * kCell;
                    // The binary measures both directions of the two-point list; the result is the same.
                    if (distToSegment(px, pz, last, cur) < 0.3f) { cell = 1; changed = true; }
                }
            if (changed) {
                std::vector<Vec2> outline = traceGrid(g_001cf150.data());
                if (outline.size() > 2) {
                    g_001cf108 = std::move(outline);
                    g_001cf138 = false;
                    ++g_001cf148;
                }
            }
            g_001cf170 = g_001cf19c;
        }
        busy = g_001cf179;
    }

    // ---- stroke of the draw / confirm modes ----------------------------------------------
    if (g_001cf179 && mode != GUARD_PAINT) {
        std::vector<Vec2>& stroke = g_001cf120;
        if (g_001cf17b && pressed &&
            (stroke.empty() || hypotf(stroke.back().x - g_001cf19c.x, stroke.back().y - g_001cf19c.y) > 0.035f) &&
            stroke.size() < 900) {
            stroke.push_back(g_001cf19c);
            ++g_001cf148;
        }
        float len = 0.0f;
        for (size_t i = 1; i < stroke.size(); ++i)
            len += hypotf(stroke[i - 1].x - stroke[i].x, stroke[i - 1].y - stroke[i].y);
        float gap = stroke.empty() ? 9.0f
                  : hypotf(stroke.front().x - stroke.back().x, stroke.front().y - stroke.back().y);

        bool released = !pressed || !canDraw;
        bool finish = released;
        bool closed = false;
        if (g_001cf108.empty() && len > 1.5f) {
            // First boundary: closes by itself at 0.1 m, or within 0.4 m after the trigger is released.
            float limit = pressed ? 0.1f : 0.4f;
            if (!(pressed && canDraw && limit <= gap)) {
                g_001cf179 = false;
                if (gap < limit) closed = true; else finish = true;
            }
        }
        if (closed) {
            g_001cf108 = fn_00182fac(stroke);
            g_001cf138 = false;
            stroke.clear();
            ++g_001cf148;
        } else if (finish) {
            g_001cf179 = false;
            if (!g_001cf108.empty()) {
                g_001cf108 = splice(g_001cf108, stroke, g_001cf1a4[0].x, g_001cf1a4[0].z);
                stroke.clear();
            } else if (len < 0.1f) {
                stroke.clear();
            }
            ++g_001cf148;
        }
        busy = true;
    }

    // ---- distances and proximity ---------------------------------------------------------
    g_001cf17a = g_001cf179;
    float proximity = 0.0f;
    if (g_001cf108.size() < 3) {
        g_001cf188 = 9.0f;
        g_001cf18c = 9.0f;
        g_001cf178 = false;
    } else {
        const float handRange = g_001cf138 ? 0.2f : 0.32f;
        const float headRange = g_001cf138 ? 0.38f : 0.55f;
        const float fade = g_001cf0d4 > 0.0f ? g_001cf0d4 * 0.8f : 0.2f;
        for (int k = 0; k < 3; ++k) {                         // 0 head, 1 left hand, 2 right hand
            if (!g_001cf1c8[k]) { g_001cf190[k] = 9.0f; continue; }
            float d = signedDistance(g_001cf108, g_001cf1a4[k].x, g_001cf1a4[k].z);
            float speed = 0.0f;                               // approach speed, at most 2.5 m/s
            if (dt > 0.001f && g_001cf190[k] < 8.0f)
                speed = std::fmax(std::fmin((g_001cf190[k] - d) / dt, 2.5f), 0.0f);
            g_001cf190[k] = d;
            float range = g_001cf0d4 > 0.0f ? g_001cf0d4 : (k == 0 ? headRange : handRange) * g_001cf0d0;
            float v = std::fmax(std::fmin(((range + speed * 0.22f) - d) / fade, 1.0f), 0.0f);
            if (v > proximity) proximity = v;
            if (k == 0) g_001cf188 = d;
        }
        float l = g_001cf1c8[1] ? g_001cf190[1] : 9.0f;
        float r = g_001cf1c8[2] ? g_001cf190[2] : 9.0f;
        g_001cf18c = l <= r ? l : r;
        if (headValid & 1)
            g_001cf178 = mode == GUARD_ACTIVE ? g_001cf188 < (g_001cf178 ? 0.06f : -0.04f) : false;
    }
    // A stationary boundary follows the user after a recenter: new circle around the head.
    if (g_001cf13b && (headValid & 1)) {
        g_001cf13b = false;
        if (g_001cf138) {
            float radius = 1.0f;
            if (!g_001cf108.empty()) {
                const Vec2& p = g_001cf108[24 % g_001cf108.size()];
                radius = hypotf(g_001cf108[0].x - p.x, g_001cf108[0].y - p.y) * 0.5f;
            }
            g_001cf108 = fn_0013d3a4(g_001cf1a4[0].x, g_001cf1a4[0].z, radius);
            ++g_001cf148;
        }
    }

    // ---- fades ---------------------------------------------------------------------------
    float target;
    if (mode == GUARD_CONFIRM || (mode == GUARD_ACTIVE && g_001cf13a))
        target = g_001cf0bc == 1 ? proximity : 1.0f;
    else if (mode == GUARD_ACTIVE) target = proximity;
    else target = mode == GUARD_PAINT ? 0.55f : 0.0f;
    float rate = target > g_001cf184 ? 14.0f : 4.0f;
    g_001cf184 += (1.0f - expf(-(dt * rate))) * (target - g_001cf184);

    float feet = 0.0f;
    if (mode == GUARD_ACTIVE) {
        if (g_001cf188 >= -0.75f) {
            float v = std::fmin(g_001cf180 + dt * 2.88f, 2.6f);     // wave grows from the near point
            g_001cf180 = g_001cf184 >= 0.01f ? v : 0.0f;
        } else {
            float k = std::fmin((-0.75f - g_001cf188) / 0.09f, 1.0f);
            g_001cf180 = (1.0f - k) * 2.6f;
        }
        if (g_001cf13c == 2) feet = 0.7f;
        else if (g_001cf13c == 1 && (headValid & 1)) {
            Vec3 look = rotate(g_001bbd5c, {0.0f, 0.0f, -1.0f});
            feet = look.y < -0.7f ? 0.7f : 0.0f;              // only while looking down steeply
        }
    } else {
        g_001cf180 = 2.6f;
    }
    g_001cf140 += (1.0f - expf(dt * -6.0f)) * (feet - g_001cf140);
    return busy;
}
