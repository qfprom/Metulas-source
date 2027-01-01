package com.stormwiwormpi.metulas;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.hardware.HardwareBuffer;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SharedMemory;
import android.util.Log;
import android.view.Surface;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import o.*;

// App side of the link to WindowServer, the helper that runs with shell rights. The helper announces itself through
// this content provider (com.stormwiwormpi.metulas.windows); after that all orders go over its binder.
// Order numbers are listed at WindowServer.onTransact.
public final class WindowLink extends ContentProvider {
    public static volatile IBinder a;             // binder of the helper (server)
    public static volatile int b;                 // version of the helper; must be 4 (serverVersion)
    public static final Binder c = new Binder();  // given to the helper so that it sees when this app dies (alive)
    public static volatile z0 d;                  // run when the helper has said hello (onConnected)

    public WindowLink() {
    }

    // Order 14: the pictures around the user with their poses; null when there are none. (fetchAround)
    public static S5 a() {
        IBinder server = a;
        if (server == null) {
            return null;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        S5 out = new S5();
        try {
            try {
                server.transact(14, data, reply, 0);
                reply.readException();
                int count = reply.readInt();
                if (count < 0) {
                    return null;
                }
                out.a = reply.createFloatArray();
                for (int n = 0; n < count; n++) {
                    out.b.add(reply.createFloatArray());
                    out.c.add(reply.createFloatArray());
                    out.f = Math.max(out.f, reply.readInt());
                    out.d.add(reply.createByteArray());
                    out.e.add((HardwareBuffer) HardwareBuffer.CREATOR.createFromParcel(reply));
                }
                out.g = reply.readString();
                return out;
            } catch (Throwable error) {
                out.close();
                Log.w("MetulasStill", "nothing around: " + String.valueOf(error));
                return null;
            }
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    // Shell command that starts the helper from this APK. (startCommand)
    public static String b(Context context) {
        return "CLASSPATH=" + context.getApplicationInfo().sourceDir + " setsid app_process /system/bin "
                + WindowServer.class.getName() + " >/dev/null 2>&1 </dev/null &";
    }

    // Sends one order. With wait the number in the answer is returned, without it 0; -1 on any error. (send)
    public static int c(int order, T5 writer, boolean wait) {
        IBinder server = a;
        if (server == null) {
            return -1;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = wait ? Parcel.obtain() : null;
        try {
            if (writer != null) {
                writer.a(data);
            }
            server.transact(order, data, reply, wait ? 0 : 1); // 1 = FLAG_ONEWAY
            if (!wait) {
                return 0;
            }
            reply.readException();
            return reply.readInt();
        } catch (Throwable ignored) {
            return -1;
        } finally {
            data.recycle();
            if (reply != null) {
                reply.recycle();
            }
        }
    }

    // Gets a screen picture: a new one (order 9) or the one the helper kept for app (order 12). First as shared memory
    // (order 13), otherwise in parts of 512 KiB (order 10). (fetchPicture)
    public static U5 d(String app) {
        int size = app == null ? c(9, null, true) : c(12, new n4(app), true);
        IBinder server = a;
        if (size <= 16 || server == null) {
            return null;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            try {
                server.transact(13, data, reply, 0);
                reply.readException();
                if (reply.readInt() == size) {
                    try (SharedMemory memory = (SharedMemory) SharedMemory.CREATOR.createFromParcel(reply)) {
                        return new U5(memory.mapReadOnly(), true);
                    }
                }
            } catch (Throwable error) {
                Log.w("MetulasWindows", "in parts instead: ".concat(String.valueOf(error)));
            }
        } finally {
            data.recycle();
            reply.recycle();
        }
        ByteBuffer whole = ByteBuffer.allocateDirect(size);
        for (int at = 0; at < size; at += 524288) {
            Parcel partData = Parcel.obtain();
            Parcel partReply = Parcel.obtain();
            try {
                partData.writeInt(at);
                partData.writeInt(Math.min(524288, size - at));
                server.transact(10, partData, partReply, 0);
                partReply.readException();
                if (partReply.readInt() < 0) {
                    return null;
                }
                whole.put(partReply.createByteArray());
            } catch (Throwable ignored) {
                return null;
            } finally {
                partData.recycle();
                partReply.recycle();
            }
        }
        return new U5(whole, false);
    }

    // Order 15: sends head poses, gets the fit between them and the motion sensor (see WindowServer.m). (fitMotion)
    public static float[] e(double[] poses) {
        IBinder server = a;
        if (server == null) {
            return null;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeDoubleArray(poses);
            server.transact(15, data, reply, 0);
            reply.readException();
            return reply.createFloatArray();
        } catch (Throwable ignored) {
            return null;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    // True when a helper of the right version is connected. (isConnected)
    public static boolean f() {
        IBinder server = a;
        return server != null && server.isBinderAlive() && b == 4;
    }

    // Rings the "bell" port of a helper that runs but is not connected, so that it says hello again. (ringBell)
    public static void g() {
        if (f()) {
            return;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", 37653), 400);
        } catch (IOException ignored) {
        }
    }

    // Calls from outside. "steam" brings a surface from a game process, allowed with the right ticket (d2.p for live
    // pictures, d2.n for Steam). "hello" brings the binder of the helper, allowed for root (0) and shell (2000) only.
    public final Bundle call(String method, String arg, Bundle extras) {
        if ("steam".equals(method) && extras != null) {
            extras.setClassLoader(Surface.class.getClassLoader());
            long ticket = extras.getLong("ticket");
            Surface surface = (Surface) extras.getParcelable("surface");
            Object loaded = d2.a; // read only, loads the class
            J4 shell = J4.Z9;
            if (ticket != 0L && ticket == d2.p && surface != null && surface.isValid()) {
                d2.r = surface;
                Log.i("Metulas", "live: the game has a surface");
                return new Bundle();
            }
            if (ticket != 0L && ticket == d2.n && surface != null && surface.isValid() && shell != null && shell.d0 != null) {
                // LEFT OUT: Steam (gives the surface to the SteamVR menu: shell.d0.g(surface, d2.e), logs
                // "steam: the game has a surface" and returns an empty Bundle)
            }
            return null;
        }
        int caller = Binder.getCallingUid();
        if ((caller != 2000 && caller != 0) || !"hello".equals(method) || extras == null) {
            throw new SecurityException();
        }
        IBinder server = extras.getBinder("server");
        if (server == null) {
            return null;
        }
        b = extras.getInt("version");
        a = server;
        try {
            server.linkToDeath(new L5(server, 0), 0);
        } catch (RemoteException ignored) {
            a = null;
        }
        z0 connected = d;
        if (connected != null) {
            connected.run();
        }
        Bundle answer = new Bundle();
        answer.putBinder("alive", c);
        return answer;
    }

    // Not used by this provider. (delete)
    public final int delete(Uri uri, String selection, String[] args) {
        return 0;
    }

    // Not used by this provider. (getType)
    public final String getType(Uri uri) {
        return null;
    }

    // Not used by this provider. (insert)
    public final Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    // Nothing to prepare. (onCreate)
    public final boolean onCreate() {
        return true;
    }

    // Not used by this provider. (query)
    public final Cursor query(Uri uri, String[] columns, String selection, String[] args, String order) {
        return null;
    }

    // Not used by this provider. (update)
    public final int update(Uri uri, ContentValues values, String selection, String[] args) {
        return 0;
    }
}
