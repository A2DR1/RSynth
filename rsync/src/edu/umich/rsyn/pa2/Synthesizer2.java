package edu.umich.rsyn.pa2;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import com.microsoft.z3.BoolExpr;
import com.microsoft.z3.Context;
import com.microsoft.z3.IntExpr;

import org.rosuda.REngine.Rserve.RserveException;

import edu.umich.rsyn.base.AST;
import edu.umich.rsyn.base.ASTNode;
import edu.umich.rsyn.base.CFG;
import edu.umich.rsyn.base.Dataframe;
import edu.umich.rsyn.base.Production;
import edu.umich.rsyn.base.Synthesizer;

public abstract class Synthesizer2 extends Synthesizer {

  public Synthesizer2(CFG cfg) throws RserveException {
    super(cfg);
    createSpecs();
  }

  // this counter counts the number of attempts for pruning
  public int attmptCounter = 0;
  // this counter counts the actual number of pruned (partial) programs
  public int prunedCounter = 0;

  public final AST run(Dataframe inEx, Dataframe outEx) {

    long start = System.currentTimeMillis();

    LinkedList<AST> worklist = new LinkedList<>();

    worklist.add(mkInitialAST());

    AST ret = null;

    while (!worklist.isEmpty()) {

      iterCounter++;

      AST ast = worklist.removeFirst();

      ASTNode openNode = selectOpenNode(ast);

      // if the ast is fully expanded
      if (openNode == null) {
        Dataframe output = interp.eval(ast, inEx);
        if (outEx.equals(output)) {
          ret = ast;
          break;
        }
      } else { // the ast is not fully expanded
        for (Production prod : cfg.getProductions(openNode.getSymbol())) {
          AST expanded = ast.expand(openNode, prod);
          if (expanded.numOfOperators() > bound) {
            continue;
          }
          // check whether we want to prune
          if (attemptToPrune(expanded)) {
            attmptCounter++;
            // check if we can prune away this expanded AST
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

  protected Context ctx = new Context();
  // # input columns
  protected IntExpr xin = ctx.mkIntConst("xin");
  // # input rows
  protected IntExpr yin = ctx.mkIntConst("yin");
  // # output columns
  protected IntExpr xout = ctx.mkIntConst("xout");
  // # output rows
  protected IntExpr yout = ctx.mkIntConst("yout");
  protected Map<String, BoolExpr> operatorToSpec = new HashMap<>();

  protected final void createSpecs() {
    {
      BoolExpr b1 = ctx.mkLe(xout, xin);
      BoolExpr b2 = ctx.mkGe(yout, yin);
      BoolExpr b = ctx.mkAnd(b1, b2);
      operatorToSpec.put("gather", b);
    }
    {
      BoolExpr b1 = ctx.mkEq(xout, ctx.mkSub(xin, ctx.mkInt(1)));
      BoolExpr b2 = ctx.mkEq(yout, yin);
      BoolExpr b = ctx.mkAnd(b1, b2);
      operatorToSpec.put("unite", b);
    }
    {
      BoolExpr b1 = ctx.mkGe(xout, xin);
      BoolExpr b2 = ctx.mkLe(yout, yin);
      BoolExpr b = ctx.mkAnd(b1, b2);
      operatorToSpec.put("spread", b);
    }
  }

  abstract boolean attemptToPrune(AST ast);

  abstract boolean prune(AST ast, Dataframe inEx, Dataframe outEx);

}
