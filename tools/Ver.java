import java.io.*; import java.net.*; import java.nio.file.*; import java.util.*;
public class Ver { public static void main(String[] a) throws Exception {
  URLClassLoader l=new URLClassLoader(new URL[]{new File(a[0]).toURI().toURL(),new File(a[1]).toURI().toURL(),new File(a[2]).toURI().toURL()},ClassLoader.getPlatformClassLoader());
  int ok=0; List<String> bad=new ArrayList<>(); Path r=Paths.get(a[0]);
  for(Path p:(Iterable<Path>)Files.walk(r).filter(x->x.toString().endsWith(".class"))::iterator){ String n=r.relativize(p).toString().replace('\\','.').replace('/','.'); n=n.substring(0,n.length()-6);
    try{ Class<?> c=Class.forName(n,false,l); java.lang.invoke.MethodHandles.lookup(); sun.misc.Unsafe u; c.getDeclaredMethods(); c.getDeclaredFields(); java.lang.reflect.Array.newInstance(c,0); link(c); ok++; }catch(Throwable t){ bad.add(n+": "+String.valueOf(t).split("\n")[0]); } }
  System.out.println("verified "+ok+" bad "+bad.size()); bad.forEach(System.out::println); }
  static java.lang.reflect.Method LINK; static { try { LINK=java.lang.invoke.MethodHandles.Lookup.class.getMethod("findClass",String.class); } catch(Exception e){} }
  static void link(Class<?> c) throws Throwable { java.lang.invoke.MethodHandles.Lookup k=java.lang.invoke.MethodHandles.privateLookupIn(c,java.lang.invoke.MethodHandles.lookup()); k.getClass(); java.lang.invoke.MethodHandles.class.getMethod("lookup"); k.accessClass(c); k.findClass(c.getName()); }
}
