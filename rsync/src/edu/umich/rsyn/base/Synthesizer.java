package edu.umich.rsyn.base;

import java.util.HashMap;
import java.util.Map;

import org.rosuda.REngine.Rserve.RserveException;

public abstract class Synthesizer {

  // the synthesizer will need an interpreter to evaluate programs
  public Interpreter interp;

  // this context-free grammar defines the search space
  public CFG cfg;
  // this is a bound on the search space
  public int bound = 3;

  // this counter counts the number of iterations of the worklist algorithm
  public int iterCounter = 0;
  // running time of the algorithm in seconds
  public int runTime = 0;

  public Synthesizer(CFG cfg) throws RserveException {
    this.interp = new Interpreter();
    this.cfg = cfg;
  }

  // given an input-output example, synthesize an ast
  public abstract AST run(Dataframe inEx, Dataframe outEx);

  private ASTNode deepSearch(AST ast, ASTNode cur) {
    if (cur.isHole()) {
      return cur;
    } else {
      ASTNode[] children = ast.getChildren(cur);
      for (int i = 0; i < children.length; i++) {
        ASTNode n = deepSearch(ast, children[i]);
        if (n != null) {
          return n;
        }
      }
    }
    return null;
  }

  protected ASTNode selectOpenNode(AST ast) {
    return deepSearch(ast, ast.getRoot());
  }

  protected AST mkInitialAST() {
    ASTNode root = new ASTNode(cfg.getStartSymbol(), null);
    Map<ASTNode, ASTNode[]> nodeToChildren = new HashMap<>();
    Map<ASTNode, ASTNode> nodeToParent = new HashMap<>();
    nodeToParent.put(root, null);
    return new AST(root, nodeToChildren, nodeToParent);
  }

}
