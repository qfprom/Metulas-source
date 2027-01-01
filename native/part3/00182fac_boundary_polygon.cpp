// Boundary (guardian) outline: clean-up of a drawn line and the ribbon mesh along it.
// Points are vec2 = (x, z) on the floor, in metres.
//   FUN_001843bc  simplifyRange      (Douglas-Peucker, 1.5 cm)
//   FUN_00182fac  cleanPolygon       (simplify, drop doubles, remove self crossings, make the winding positive)
//   FUN_001879bc  buildRibbon        (flat band of 0.2 m width along the outline)
//   FUN_00187d00  pushQuad
// The std::vector growth code of the original is replaced by push_back.

#include <cmath>
#include <cstdint>
#include <vector>

struct Vec2 { float x, y; };

static float clamp01(float v) { v = std::fmin(v, 1.0f); return v <= 0.0f ? 0.0f : v; }

// @001843bc  Marks in `keep` the points between lo and hi that are more than 0.015 m away from the chord.
void FUN_001843bc(const std::vector<Vec2>& p, size_t lo, size_t hi, std::vector<uint8_t>& keep) {
    while (lo + 1 < hi) {
        const Vec2 a = p[lo], b = p[hi];
        const Vec2 ab{b.x - a.x, b.y - a.y}, ba{a.x - b.x, a.y - b.y};
        const float lab = ab.x * ab.x + ab.y * ab.y, lba = ba.x * ba.x + ba.y * ba.y;
        float best = 0.0f;
        size_t at = lo;
        for (size_t i = lo + 1; i != hi; ++i) {
            // Distance to the segment, measured from both ends; the smaller one counts.
            float t = lab > 1e-9f ? clamp01(((p[i].x - a.x) * ab.x + (p[i].y - a.y) * ab.y) / lab) : 0.0f;
            float d1 = std::fmin(hypotf(p[i].x - a.x - t * ab.x, p[i].y - a.y - t * ab.y), 1e9f);
            float u = lba > 1e-9f ? clamp01(((p[i].x - b.x) * ba.x + (p[i].y - b.y) * ba.y) / lba) : 0.0f;
            float d2 = hypotf(p[i].x - b.x - u * ba.x, p[i].y - b.y - u * ba.y);
            float d = d1 <= d2 ? d1 : d2;
            if (d > best) { best = d; at = i; }
        }
        if (best <= 0.015f) break;
        keep[at] = 1;
        FUN_001843bc(p, lo, at, keep);
        lo = at;
    }
}

static float signedArea(const std::vector<Vec2>& p) {
    float s = 0.0f;
    for (size_t i = 0; i < p.size(); ++i) {
        const Vec2& n = p[i + 1 == p.size() ? 0 : i + 1];
        s += p[i].x * n.y - n.x * p[i].y;
    }
    return s * 0.5f;
}

// @00182fac  Returns an empty vector when fewer than 3 points are left.
std::vector<Vec2> FUN_00182fac(const std::vector<Vec2>& in) {
    std::vector<Vec2> out;
    const size_t n = in.size();
    if (n < 3) return out;

    std::vector<uint8_t> keep(n, 0);
    keep[n - 1] = 1;
    keep[0] = 1;
    FUN_001843bc(in, 0, n - 1, keep);
    for (size_t i = 0; i < n; ++i)
        if (keep[i] && (out.empty() || hypotf(out.back().x - in[i].x, out.back().y - in[i].y) > 0.02f))
            out.push_back(in[i]);
    if (out.size() > 3 && hypotf(out[0].x - out.back().x, out[0].y - out.back().y) < 0.04f)
        out.pop_back();

    // Cut off loops: at the first crossing of two edges the outline falls into two parts; the larger one stays.
    for (int pass = 0; pass != 60; ++pass) {
        const size_t m = out.size();
        bool cut = false;
        for (size_t i = 0; i < m && !cut; ++i) {
            for (size_t j = i + 2; j < m; ++j) {
                if (i == 0 && j == m - 1) continue;             // these two edges share point 0
                const Vec2 a = out[i], c = out[j];
                const Vec2 d1{out[i + 1].x - a.x, out[i + 1].y - a.y};
                const Vec2& e = out[j + 1 == m ? 0 : j + 1];
                const Vec2 d2{e.x - c.x, e.y - c.y};
                const float den = d1.x * d2.y - d1.y * d2.x;
                if (std::fabs(den) < 1e-9f) continue;
                const Vec2 r{c.x - a.x, c.y - a.y};
                const float t = (r.x * d2.y - r.y * d2.x) / den;
                if (!(t >= 0.0f && t <= 1.0f)) continue;
                const float u = (r.x * d1.y - r.y * d1.x) / den;
                if (!(u >= 0.0f && u <= 1.0f)) continue;

                const Vec2 x{a.x + t * d1.x, a.y + t * d1.y};
                std::vector<Vec2> A, B{x};
                for (size_t k = 0; k <= i; ++k) A.push_back(out[k]);
                A.push_back(x);
                for (size_t k = j + 1; k < m; ++k) A.push_back(out[k]);
                for (size_t k = i + 1; k <= j; ++k) B.push_back(out[k]);
                out = std::fabs(signedArea(A)) < std::fabs(signedArea(B)) ? B : A;
                cut = true;
                break;
            }
        }
        if (!cut) break;
    }

    if (out.size() < 3) { out.clear(); return out; }
    if (signedArea(out) < 0.0f)
        for (size_t i = 0, k = out.size() - 1; i < k; ++i, --k) std::swap(out[i], out[k]);
    return out;
}

// 24-byte vertex of the boundary mesh.
struct RibbonVertex {
    float x, y, z;
    float along;      // distance from the start of the line, metres
    float side;       // -1 inner edge, +1 outer edge
    float zero;       // always 0
};

// @00187d00  Two triangles: a b c, a c d.
void FUN_00187d00(std::vector<RibbonVertex>& v, const RibbonVertex& a, const RibbonVertex& b,
                  const RibbonVertex& c, const RibbonVertex& d) {
    v.push_back(a); v.push_back(b); v.push_back(c);
    v.push_back(a); v.push_back(c); v.push_back(d);
}

// @001879bc  Appends a horizontal band at height y, 0.1 m to each side of the line, with mitred corners.
//   closed bit 0: the last point connects to the first.
// Called by FUN_00175b64 with y for the finished outline (g_001cf108, closed) and y + 0.002 for the line that is
// being drawn (g_001cf120, open).
void FUN_001879bc(float y, std::vector<RibbonVertex>& out, const std::vector<Vec2>& p, uint32_t closed) {
    const size_t n = p.size();
    if (n < 2) return;
    const bool loop = closed & 1;
    std::vector<Vec2> off(n);
    for (size_t i = 0; i < n; ++i) {
        const size_t prev = loop ? (n + i - 1) % n : i - (i != 0);
        const size_t next = loop ? (i == n - 1 ? 0 : i + 1) : (i + 1 < n ? i + 1 : i);
        const Vec2 a = p[prev], b = p[i], c = p[next];
        float inLen = hypotf(a.x - b.x, a.y - b.y);
        float outLen = hypotf(b.x - c.x, b.y - c.y);
        const float ol = outLen <= 1e-5f ? 1e-5f : outLen;
        Vec2 in = inLen <= 0.0001f ? Vec2{(c.x - b.x) / ol, (c.y - b.y) / ol}
                                   : Vec2{(b.x - a.x) / inLen, (b.y - a.y) / inLen};
        Vec2 o = outLen > 0.0001f ? Vec2{(c.x - b.x) / ol, (c.y - b.y) / ol} : in;
        // Sum of the two directions; very sharp turns use the outgoing direction only.
        Vec2 s{in.x + o.x, in.y + o.y};
        float l = hypotf(-s.y, s.x);
        if (!(l >= 0.3f)) { s = o; l = 1.0f; }
        float cosHalf = (s.x * o.x + s.y * o.y) / l;
        if (cosHalf <= 0.3f) cosHalf = 0.3f;
        const float miter = std::fmin(1.0f / cosHalf, 1.6f);
        off[i] = {-s.y * (miter / l) * 0.1f, s.x * (miter / l) * 0.1f};
    }
    float along = 0.0f;
    for (size_t i = 0; i != n - (loop ? 0 : 1); ++i) {
        const size_t k = (i + 1) % n;
        const float end = along + hypotf(p[i].x - p[k].x, p[i].y - p[k].y);
        FUN_00187d00(out,
            {p[i].x - off[i].x, y, p[i].y - off[i].y, along, -1.0f, 0.0f},
            {p[i].x + off[i].x, y, p[i].y + off[i].y, along,  1.0f, 0.0f},
            {p[k].x + off[k].x, y, p[k].y + off[k].y, end,    1.0f, 0.0f},
            {p[k].x - off[k].x, y, p[k].y - off[k].y, end,   -1.0f, 0.0f});
        along = end;
    }
}
