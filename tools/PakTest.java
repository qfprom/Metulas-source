import java.io.*; import java.lang.reflect.*; import java.nio.*; import java.nio.channels.*; import java.nio.file.*; import java.util.*;
// Opens the new pack with the converted reader code (class z5) and compares every file with the extracted one.
public class PakTest {
    static Field f(Class<?> c, String n) throws Exception { Field x = c.getDeclaredField(n); x.setAccessible(true); return x; }
    public static void main(String[] a) throws Exception {
        Class<?> z = Class.forName("o.Lc_z5"); RandomAccessFile pak = new RandomAccessFile(a[0], "r"); FileChannel ch = pak.getChannel();
        Method L = z.getMethod("L", FileChannel.class, byte[].class, long.class), V = z.getMethod("V", byte[].class, int.class, long.class), K = z.getMethod("K", Class.forName("android.content.Context"), String.class), s = z.getMethod("s", String.class), p = z.getMethod("p", long.class);
        byte[] head = new byte[16]; L.invoke(null, ch, head, 0L); ByteBuffer h = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN); int n = h.getInt(4), seed = h.getInt(8);
        byte[] t = new byte[n * 24]; L.invoke(null, ch, t, 16L); V.invoke(null, t, t.length, ((long) seed & 4294967295L) * 0x9e3779b97f4a7c15L ^ 0x51a7f3c9d2e8b401L);
        ByteBuffer b = ByteBuffer.wrap(t).order(ByteOrder.LITTLE_ENDIAN); long[] hs = new long[n], os = new long[n]; int[] ss = new int[n], se = new int[n];
        for (int i = 0; i < n; i++) { hs[i] = b.getLong(i * 24); os[i] = b.getLong(i * 24 + 8); ss[i] = b.getInt(i * 24 + 16); se[i] = b.getInt(i * 24 + 20); }
        f(z, "k").set(null, pak); f(z, "l").setLong(null, 0L); f(z, "m").set(null, hs); f(z, "n").set(null, os); f(z, "o").set(null, ss); f(z, "p").set(null, se); f(z, "j").setBoolean(null, true); f(z, "i").setBoolean(null, true);
        int named = 0, bad = 0, found = 0; Path root = Paths.get(a[1]);
        for (String line : Files.readAllLines(root.resolve("index.json"))) {
            String[] q = line.split("\""); if (q.length < 4) continue; long hash = Long.parseUnsignedLong(q[1], 16);
            if ((Integer) p.invoke(null, hash) >= 0) found++; else System.out.println("not found " + q[3]);
            if (q[3].startsWith("_unnamed")) continue; named++;
            if ((Long) s.invoke(null, q[3]) != hash) System.out.println("hash differs " + q[3]);
            if (!Arrays.equals((byte[]) K.invoke(null, null, q[3]), Files.readAllBytes(root.resolve(q[3])))) { bad++; System.out.println("differs " + q[3]); }
        }
        System.out.println("entries " + n + ", found by search " + found + ", named files read " + named + ", wrong " + bad);
    }
}
