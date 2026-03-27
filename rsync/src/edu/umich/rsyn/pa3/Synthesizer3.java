package edu.umich.rsyn.pa3;

import java.util.Comparator;
import java.util.PriorityQueue;

import org.rosuda.REngine.Rserve.RserveException;

import edu.umich.rsyn.base.AST;
import edu.umich.rsyn.base.ASTNode;
import edu.umich.rsyn.base.CFG;
import edu.umich.rsyn.base.Dataframe;
import edu.umich.rsyn.base.Production;
import edu.umich.rsyn.base.Synthesizer;

public abstract class Synthesizer3 extends Synthesizer {

  public Synthesizer3(CFG cfg) throws RserveException {
    super(cfg);
  }

  // this counter counts the number of attempts for pruning
  public int attmptCounter = 0;
  // this counter counts the actual number of pruned (partial) programs
  public int prunedCounter = 0;

  @Override
  public final AST run(Dataframe inEx, Dataframe outEx) {

    long start = System.currentTimeMillis();

    AST ret = null;

    // a worklist based on priority queue
    Comparator<AST> comparator = new ASTComparator();
    PriorityQueue<AST> worklist = new PriorityQueue<>(comparator);

    worklist.add(mkInitialAST());

    while (!worklist.isEmpty()) {

      iterCounter++;

      AST ast = worklist.poll();

      ASTNode openNode = selectOpenNode(ast);

      if (openNode == null) {
        Dataframe output = interp.eval(ast, inEx);
        if (outEx.equals(output)) {
          ret = ast;
          break;
        }
      } else {
        for (Production prod : cfg.getProductions(openNode.getSymbol())) {
          AST expanded = ast.expand(openNode, prod);
          if (expanded.numOfOperators() > bound) {
            continue;
          }
          if (attemptToPrune(expanded)) {
            attmptCounter++;
            if (prune(expanded, inEx, outEx)) {
              prunedCounter++;
              continue;
            }
          }
          worklist.add(expanded);
        }
      }
    }

    long end = System.currentTimeMillis();
    runTime = (int) (end - start) / 1000;

    return ret;
  }

  class ASTComparator implements Comparator<AST> {
    @Override
    public int compare(AST ast1, AST ast2) {
      return computeAstCost(ast1) - computeAstCost(ast2);
    }
  }

  protected final boolean attemptToPrune(AST ast) {
    return false;
  }

  protected final boolean prune(AST ast, Dataframe inEx, Dataframe outEx) {
    return false;
  }

  abstract int computeAstCost(AST ast);

}