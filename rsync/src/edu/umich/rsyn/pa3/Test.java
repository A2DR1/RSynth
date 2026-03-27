package edu.umich.rsyn.pa3;

import org.rosuda.REngine.Rserve.RserveException;

import edu.umich.rsyn.base.AST;
import edu.umich.rsyn.base.CFG;
import edu.umich.rsyn.base.Dataframe;

public class Test extends edu.umich.rsyn.pa2.Test {

  public static void main(String[] args) throws RserveException {
    new Test().test();
  }

  protected void test() throws RserveException {
    CFG cfg = mkCFG();
    Synthesizer3 syn = new MySynthesizer3(cfg);
    Dataframe inEx = mkInEx();
    Dataframe outEx = mkOutEx();
    runSynthesizer(syn, inEx, outEx);
  }

  protected void runSynthesizer(Synthesizer3 syn, Dataframe inEx, Dataframe outEx) throws RserveException {
    System.out.println("Synthesizing...\n");
    AST ast = syn.run(inEx, outEx);
    if (ast == null) {
      System.out.println("Synthesis failed" + "\n");
    } else {
      System.out.println("Synthesized program: \n" + ast.toR() + "\n");
    }
    System.out.println("Iterations: " + syn.iterCounter);
    System.out.println("Attempts: " + syn.attmptCounter);
    System.out.println("Pruned: " + syn.prunedCounter);
    System.out.println("Synthesis time: " + syn.runTime + " seconds");
  }

}
