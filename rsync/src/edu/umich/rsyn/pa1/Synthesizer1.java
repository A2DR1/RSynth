package edu.umich.rsyn.pa1;

import java.util.LinkedList;

import org.rosuda.REngine.Rserve.RserveException;

import edu.umich.rsyn.base.AST;
import edu.umich.rsyn.base.CFG;
import edu.umich.rsyn.base.Dataframe;
import edu.umich.rsyn.base.Synthesizer;

public abstract class Synthesizer1 extends Synthesizer {

  public Synthesizer1(CFG cfg) throws RserveException {
    super(cfg);
  }

  @Override
  public final AST run(Dataframe inEx, Dataframe outEx) {

    long start = System.currentTimeMillis();

    LinkedList<AST> worklist = new LinkedList<>();

    worklist.add(mkInitialAST());

    AST ret = null;

    // a worklist algorithm that performs top-down search
    while (!worklist.isEmpty()) {
      iterCounter++;

      AST result = search(inEx, outEx, worklist);
      if (result != null) {
        ret = result;
        break;
      }
    }

    long end = System.currentTimeMillis();
    runTime = (int) (end - start) / 1000;

    return ret;
  }

  public abstract AST search(Dataframe inEx, Dataframe outEx, LinkedList<AST> worklist);

}
