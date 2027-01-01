import com.sun.source.tree.*; import com.sun.source.util.*;
import javax.lang.model.element.Modifier; import javax.tools.*; import java.net.URI; import java.nio.file.*; import java.util.*; import java.util.regex.*; import java.util.stream.*;
/** Joins the decompiled pieces and gives every class of package o a name that is unique without regard to case. */
public class Assemble {
    static Set<String> classes = new TreeSet<>();
    static String name(String c) { return (Character.isLowerCase(c.charAt(0)) ? "Lc_" : "Uc_") + c; }
    record Edit(int from, int to, String text) {}
    static Map<String, Map<String, Set<Integer>>> statics = new HashMap<>(), members = new HashMap<>(); // class: member name: argument counts (-1 = field)
    static Map<String, Map<String, String>> fields = new HashMap<>();
    static void index(String cn, String src) throws Exception {
        JavacTask k = (JavacTask) ToolProvider.getSystemJavaCompiler().getTask(null, null, d -> {}, null, null, List.of(new SimpleJavaFileObject(URI.create("string:///X.java"), JavaFileObject.Kind.SOURCE) { public CharSequence getCharContent(boolean b) { return src; } }));
        for (Tree t : k.parse().iterator().next().getTypeDecls()) if (t instanceof ClassTree c) for (Tree x : c.getMembers()) {
            if (x instanceof MethodTree m) { for (var map : m.getModifiers().getFlags().contains(Modifier.STATIC) ? List.of(statics, members) : List.of(members)) map.computeIfAbsent(cn, z -> new HashMap<>()).computeIfAbsent(m.getName().toString(), z -> new HashSet<>()).add(m.getParameters().size()); }
            else if (x instanceof VariableTree v) { fields.computeIfAbsent(cn, z -> new HashMap<>()).put(v.getName().toString(), v.getType().toString());
                for (var map : v.getModifiers().getFlags().contains(Modifier.STATIC) ? List.of(statics, members) : List.of(members)) map.computeIfAbsent(cn, z -> new HashMap<>()).computeIfAbsent(v.getName().toString(), z -> new HashSet<>()).add(-1); } } }
    /** For a bare name that is both a field of this class and a class: does the member belong to the class? */
    static boolean meansClass(String owner, String n, String member, int args) {
        String ft = fields.getOrDefault(owner, Map.of()).get(n); if (ft == null) return true;
        boolean st = statics.getOrDefault(n, Map.of()).getOrDefault(member, Set.of()).contains(args); if (!st) return false;
        if (ft.matches("int|boolean|long|float|double|byte|short|char")) return true;
        if (!owner.equals("J4")) return true; // there, fields are written with "this."
        return !members.getOrDefault(ft.replaceFirst("^o\\.", ""), Map.of()).getOrDefault(member, Set.of()).contains(args); }
    public static void main(String[] a) throws Exception {
        Path in = Path.of(a[0]), out = Path.of(a[1]);
        Map<String, String> sources = new TreeMap<>(); Map<String, Integer> fq = new TreeMap<>();
        StringBuilder shell = new StringBuilder(), r3 = new StringBuilder();
        List<Path> files; try (Stream<Path> w = Files.walk(in)) { files = w.filter(p -> p.toString().endsWith(".java")).sorted().toList(); }
        for (Path p : files) {
            String rel = in.relativize(p).toString().replace('\\', '/'), t = Files.readString(p).replace("\r", "").replace("/* synthetic */ ", "");
            Matcher m = Pattern.compile("(?m)^import (static )?([\\w.]+);").matcher(t);
            while (m.find()) if (m.group(1) == null) fq.merge(m.group(2), 1, Integer::sum);
            if (t.startsWith("// FRAGMENT")) { if (rel.startsWith("o/J4/")) shell.append("// ").append(p.getFileName()).append("\n").append(t.substring(11)).append("\n"); else r3.append(t.substring(11)); }
            else { String cn = p.getParent().getFileName().toString().replaceAll("\\.1$", "");
                boolean o = t.contains("\npackage o;") || t.startsWith("package o;"); if (o) classes.add(cn); sources.put((o ? "o/" : "com/stormwiwormpi/metulas/") + cn, t); }
        }
        classes.add("J4"); if (r3.length() > 0) classes.add("R3"); for (String s : a[2].split(",")) classes.add(s);
        // One import per simple name, the one used most.
        Map<String, String> best = new HashMap<>(); fq.forEach((k, v) -> { String s = k.substring(k.lastIndexOf('.') + 1); if (!best.containsKey(s) || fq.get(best.get(s)) < v) best.put(s, k); });
        try (Stream<String> l = Files.lines(Path.of(a[3]))) { l.forEach(k -> best.putIfAbsent(k.substring(k.lastIndexOf('.') + 1), k)); }
        sources.put("o/J4", "package o;\nIMPORTS\npublic final class J4 {\n" + shell + "}\n");
        if (r3.length() > 0) sources.put("o/R3", "package o;\nIMPORTS\npublic final class R3 implements android.media.AudioManager.OnAudioFocusChangeListener {\n" + r3 + "}\n");
        int n = 0;
        for (var e : sources.entrySet()) index(e.getKey().substring(e.getKey().lastIndexOf('/') + 1), e.getValue().replace("IMPORTS\n", ""));
        for (var e : sources.entrySet()) {
            String t = e.getValue(), simple = e.getKey().substring(e.getKey().lastIndexOf('/') + 1); boolean o = e.getKey().startsWith("o/");
            Set<String> have = new HashSet<>(); Matcher m = Pattern.compile("(?m)^import (?:static )?[\\w.]+\\.(\\w+);").matcher(t); while (m.find()) have.add(m.group(1));
            String body = t.replaceAll("(?s)/\\*.*?\\*/|//[^\n]*|\"(?:\\\\.|[^\"\\\\\n])*\"", " ");
            TreeSet<String> add = new TreeSet<>(); Set<String> seen = new HashSet<>(); m = Pattern.compile("(?<![\\w.$])([A-Z]\\w*)").matcher(body);
            while (m.find()) { String s = m.group(1); if (!seen.add(s)) continue; if (s.length() > 2 && !classes.contains(s) && !have.contains(s) && !s.equals(simple) && best.containsKey(s) && !best.get(s).matches("java\\.lang\\.\\w+") && !Pattern.compile("(?:class|interface|enum) " + s + "\\b").matcher(body).find()) add.add("import " + best.get(s) + ";"); }
            String imp = String.join("\n", add);
            if (t.contains("IMPORTS\n")) t = t.replace("IMPORTS\n", imp + "\n"); else t = t.replaceFirst("(?m)^package [^\n]*\n", "$0" + Matcher.quoteReplacement(imp) + "\n");
            t = rename(t, e.getKey());
            Path f = out.resolve((o ? "o/" + name(simple) : e.getKey()) + ".java"); Files.createDirectories(f.getParent()); Files.writeString(f, t); n++;
        }
        System.out.println(n + " classes written, " + classes.size() + " renamed");
    }
    static String rename(String src, String label) throws Exception {
        JavaCompiler c = ToolProvider.getSystemJavaCompiler();
        JavacTask k = (JavacTask) c.getTask(null, null, d -> { if (d.getKind() == Diagnostic.Kind.ERROR) System.out.println("PARSE " + label + ":" + d.getLineNumber() + " " + d.getMessage(null)); }, null, null,
            List.of(new SimpleJavaFileObject(URI.create("string:///X.java"), JavaFileObject.Kind.SOURCE) { public CharSequence getCharContent(boolean b) { return src; } }));
        CompilationUnitTree u = k.parse().iterator().next(); SourcePositions sp = Trees.instance(k).getSourcePositions(); List<Edit> edits = new ArrayList<>(); boolean inO = label.startsWith("o/"); String self = label.substring(label.lastIndexOf('/') + 1); Set<String> imported = new HashSet<>(), used = new TreeSet<>();
        for (ImportTree i : u.getImports()) { String q = i.getQualifiedIdentifier().toString(); if (q.equals("o.*")) imported.addAll(classes); else if (q.startsWith("o.")) imported.add(q.substring(2)); }
        new TreePathScanner<Void, Void>() {
            final Deque<Set<String>> scope = new ArrayDeque<>(); final Set<String> nested = new HashSet<>();
            boolean local(String s) { return scope.stream().anyMatch(x -> x.contains(s)); }
            boolean cls(String s) { return classes.contains(s) && !nested.contains(s) && (inO || imported.contains(s) || !s.equals("R")); }
            void at(int p, String s) { edits.add(new Edit(p, p + s.length(), name(s))); }
            void type(Tree t) { if (t == null) return;
                if (t instanceof IdentifierTree i) { String s = i.getName().toString(); if (cls(s)) { used.add(s); at((int) sp.getStartPosition(u, t), s); } }
                else if (t instanceof MemberSelectTree ms) { String s = ms.getIdentifier().toString(); if (ms.getExpression().toString().equals("o") && classes.contains(s)) { int end = (int) sp.getEndPosition(u, t); used.add(s); edits.add(new Edit((int) sp.getStartPosition(u, t), end, name(s))); } else type(ms.getExpression()); }
                else if (t instanceof ArrayTypeTree x) type(x.getType());
                else if (t instanceof ParameterizedTypeTree x) { type(x.getType()); x.getTypeArguments().forEach(this::type); }
                else if (t instanceof WildcardTree x) type(x.getBound());
                else if (t instanceof UnionTypeTree x) x.getTypeAlternatives().forEach(this::type);
                else if (t instanceof AnnotatedTypeTree x) type(x.getUnderlyingType()); }
            void expr(ExpressionTree t, String member, int args) { // receiver of a member: a class when no local variable or field fits
                if (t instanceof IdentifierTree i) { String s = i.getName().toString(); if (!local(s) && cls(s) && meansClass(self, s, member, args)) type(t); }
                else if (t instanceof MemberSelectTree ms && ms.getExpression() instanceof IdentifierTree i && i.getName().contentEquals("o") && classes.contains(ms.getIdentifier().toString())) type(t);
                else scan(t, null); }
            public Void visitImport(ImportTree t, Void v) { String q = t.getQualifiedIdentifier().toString(); Matcher m = Pattern.compile("^o\\.(\\w+)").matcher(q);
                if (m.find() && classes.contains(m.group(1))) { int s = src.indexOf("o." + m.group(1), (int) sp.getStartPosition(u, t)); at(s + 2, m.group(1)); } return null; }
            public Void visitClass(ClassTree t, Void v) { String s = t.getSimpleName().toString(); boolean top = getCurrentPath().getParentPath().getLeaf() == u;
                if (top && inO) { Matcher m = Pattern.compile("(?:class|interface|enum) +(" + s + ")\\b").matcher(src); int from = (int) sp.getStartPosition(u, t); int mod = (int) sp.getEndPosition(u, t.getModifiers()); if (m.find(Math.max(from, mod))) at(m.start(1), s);
                    for (Tree x : t.getMembers()) if (x instanceof ClassTree n) nested.add(n.getSimpleName().toString()); }
                t.getTypeParameters().forEach(x -> x.getBounds().forEach(this::type)); type(t.getExtendsClause()); t.getImplementsClause().forEach(this::type);
                scope.push(new HashSet<>()); t.getMembers().forEach(x -> scan(x, null)); scope.pop(); return null; }
            public Void visitMethod(MethodTree t, Void v) { ClassTree owner = (ClassTree) getCurrentPath().getParentPath().getLeaf();
                if (t.getReturnType() == null && inO && cls(owner.getSimpleName().toString())) { String s = owner.getSimpleName().toString(); int st = (int) sp.getStartPosition(u, t); if (sp.getEndPosition(u, t) > 0) { int from = Math.max(st, (int) sp.getEndPosition(u, t.getModifiers())); Matcher m = Pattern.compile("\\b" + s + " *\\(").matcher(src); if (m.find(from) && m.start() < sp.getEndPosition(u, t)) at(m.start(), s); } }
                type(t.getReturnType()); t.getThrows().forEach(this::type); scope.push(new HashSet<>()); t.getParameters().forEach(x -> scan(x, null)); scan(t.getBody(), null); scope.pop(); return null; }
            public Void visitVariable(VariableTree t, Void v) { type(t.getType()); if (!(getCurrentPath().getParentPath().getLeaf() instanceof ClassTree)) scope.peek().add(t.getName().toString()); scan(t.getInitializer(), null); return null; }
            public Void visitAssignment(AssignmentTree t, Void v) { // X.field = ... in a static initialiser of X: final fields need the plain name
                if (t.getVariable() instanceof MemberSelectTree ms && ms.getExpression().toString().equals(self)) { boolean st = false; for (TreePath p = getCurrentPath(); p != null; p = p.getParentPath()) if (p.getLeaf() instanceof BlockTree bl && bl.isStatic()) st = true;
                    if (st) { int from = (int) sp.getStartPosition(u, ms); edits.add(new Edit(from, from + self.length() + 1, "")); return scan(t.getExpression(), null); } } return super.visitAssignment(t, v); }
            public Void visitBlock(BlockTree t, Void v) { scope.push(new HashSet<>()); super.visitBlock(t, v); scope.pop(); return null; }
            public Void visitForLoop(ForLoopTree t, Void v) { scope.push(new HashSet<>()); super.visitForLoop(t, v); scope.pop(); return null; }
            public Void visitEnhancedForLoop(EnhancedForLoopTree t, Void v) { scope.push(new HashSet<>()); super.visitEnhancedForLoop(t, v); scope.pop(); return null; }
            public Void visitLambdaExpression(LambdaExpressionTree t, Void v) { scope.push(new HashSet<>()); super.visitLambdaExpression(t, v); scope.pop(); return null; }
            public Void visitCatch(CatchTree t, Void v) { scope.push(new HashSet<>()); super.visitCatch(t, v); scope.pop(); return null; }
            public Void visitTry(TryTree t, Void v) { scope.push(new HashSet<>()); super.visitTry(t, v); scope.pop(); return null; }
            public Void visitNewClass(NewClassTree t, Void v) { type(t.getIdentifier()); t.getArguments().forEach(x -> scan(x, null)); if (t.getClassBody() != null) { scope.push(new HashSet<>()); t.getClassBody().getMembers().forEach(x -> scan(x, null)); scope.pop(); } return null; }
            public Void visitNewArray(NewArrayTree t, Void v) { type(t.getType()); t.getDimensions().forEach(x -> scan(x, null)); if (t.getInitializers() != null) t.getInitializers().forEach(x -> scan(x, null)); return null; }
            public Void visitTypeCast(TypeCastTree t, Void v) { type(t.getType()); return scan(t.getExpression(), null); }
            public Void visitInstanceOf(InstanceOfTree t, Void v) { scan(t.getExpression(), null); if (t.getPattern() != null) return scan(t.getPattern(), null); type(t.getType()); return null; }
            public Void visitMemberSelect(MemberSelectTree t, Void v) { String m = t.getIdentifier().toString(); int args = getCurrentPath().getParentPath().getLeaf() instanceof MethodInvocationTree c && c.getMethodSelect() == t ? c.getArguments().size() : -1;
                if (m.equals("this") || m.equals("class")) type(t.getExpression()); else expr(t.getExpression(), m, args); return null; }
            public Void visitMemberReference(MemberReferenceTree t, Void v) { expr(t.getQualifierExpression(), t.getName().toString(), 0); return null; }
            public Void visitMethodInvocation(MethodInvocationTree t, Void v) { t.getTypeArguments().forEach(this::type); scan(t.getMethodSelect(), null); t.getArguments().forEach(x -> scan(x, null)); return null; }
        }.scan(u, null);
        StringBuilder b = new StringBuilder(src.length() + 65536); int[] pos = {0};
        edits.stream().distinct().sorted(Comparator.comparingInt((Edit x) -> x.from)).forEach(x -> { if (x.from >= pos[0]) { b.append(src, pos[0], x.from).append(x.text); pos[0] = x.to; } }); b.append(src, pos[0], src.length()); String res = b.toString();
        if (!inO) { String imp = used.stream().map(x -> "import o." + name(x) + ";\n").collect(Collectors.joining()); res = res.replaceFirst("(?m)^package [^\n]*\n", "$0" + imp); }
        return res;
    }
}
