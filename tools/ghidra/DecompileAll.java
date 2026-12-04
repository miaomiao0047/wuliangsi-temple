import ghidra.app.script.GhidraScript;
import ghidra.app.decompiler.DecompInterface;
import ghidra.app.decompiler.DecompileResults;
import ghidra.program.model.listing.Function;
import ghidra.program.model.listing.FunctionIterator;
import java.io.FileWriter;
import java.io.PrintWriter;

public class DecompileAll extends GhidraScript {
    public void run() throws Exception {
        String out = "D:/Tools/REA/_ghidra_out/elevate_decompiled.c";
        DecompInterface di = new DecompInterface();
        if (!di.openProgram(currentProgram)) {
            println("ERROR: cannot open program for decompilation");
            return;
        }
        PrintWriter pw = new PrintWriter(new FileWriter(out));
        FunctionIterator it = currentProgram.getFunctionManager().getFunctions(true);
        int count = 0;
        while (it.hasNext()) {
            Function f = it.next();
            String name = f.getName();
            DecompileResults dr = di.decompileFunction(f, 120, monitor);
            String res = (dr != null && dr.decompileCompleted() && dr.getDecompiledFunction() != null)
                ? dr.getDecompiledFunction().getC() : "/* decompile failed */";
            pw.println("/* ===== " + name + " @ " + f.getEntryPoint() + " ===== */");
            pw.println(res);
            pw.println();
            count++;
            if (count % 50 == 0) println("decompiled " + count + " functions...");
        }
        pw.close();
        println("DONE: " + count + " functions -> " + out);
    }
}
