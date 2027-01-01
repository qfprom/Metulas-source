import ghidra.app.script.GhidraScript;
import ghidra.app.decompiler.*;
import ghidra.program.model.listing.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class ExportAll extends GhidraScript {
    public void run() throws Exception {
        String out = getScriptArgs()[0];
        DecompInterface d = new DecompInterface();
        d.toggleSyntaxTree(false);
        d.openProgram(currentProgram);
        int ok = 0, bad = 0;
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream(out), StandardCharsets.UTF_8))) {
            for (Function f : currentProgram.getFunctionManager().getFunctions(true)) {
                if (f.isExternal() || f.isThunk()) continue;
                String full = f.getName(true);
                if (full.contains("tensorflow")) continue;
                w.println("//@@ " + f.getEntryPoint() + " " + full);
                DecompileResults r = d.decompileFunction(f, 180, monitor);
                if (r != null && r.decompileCompleted()) { w.println(r.getDecompiledFunction().getC()); ok++; }
                else { w.println("// FAILED " + (r == null ? "" : r.getErrorMessage())); bad++; }
            }
        }
        println("EXPORT ok=" + ok + " failed=" + bad);
    }
}
