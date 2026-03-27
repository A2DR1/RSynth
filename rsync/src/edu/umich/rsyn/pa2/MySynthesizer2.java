package edu.umich.rsyn.pa2;

import org.rosuda.REngine.Rserve.RserveException;

import com.microsoft.z3.BoolExpr;
import com.microsoft.z3.Context;
import com.microsoft.z3.Expr;
import com.microsoft.z3.IntExpr;
import com.microsoft.z3.Solver;

import edu.umich.rsyn.base.AST;
import edu.umich.rsyn.base.ASTNode;
import edu.umich.rsyn.base.CFG;
import edu.umich.rsyn.base.Dataframe;

public class MySynthesizer2 extends Synthesizer2 {

    public MySynthesizer2(CFG cfg) throws RserveException {
        super(cfg);

    }

    @Override
    boolean attemptToPrune(AST ast) {
        // add your code here
        // perform pruning only for programs whose leftmost path is complete and all other nodes are ?’s.
        ASTNode bottomLeftNode = ast.getBottomLeftNode();
        if (bottomLeftNode.isHole()) { // leftmost path is not complete
            return false;
        }
        ASTNode root = ast.getRoot();
        while (root.equals(bottomLeftNode) == false) {
            ASTNode[] children = ast.getChildren(root);
            for (ASTNode child : children) {
                if (child != ast.getChildren(root)[0]) { // not in leftmost path
                    if (!child.isHole()) {
                        return false;
                    }
                }
            }
            root = ast.getChildren(root)[0];
        }
        return true; // default implementation
        // return false;
    }

    @Override
    boolean prune(AST ast, Dataframe inEx, Dataframe outEx) {
        // add your code here
        // throw new RuntimeException();
        ASTNode bottomLeftNode = ast.getBottomLeftNode();

        ASTNode root = ast.getRoot();
        ASTNode current = bottomLeftNode;

        Solver solver = ctx.mkSolver();
        
        int index = 0;

        IntExpr x_0 = ctx.mkIntConst("x_" + index);
        IntExpr y_0 = ctx.mkIntConst("y_" + index);
        BoolExpr initial = ctx.mkAnd(
                ctx.mkEq(x_0, ctx.mkInt(inEx.numOfCols())),
                ctx.mkEq(y_0, ctx.mkInt(inEx.numOfRows()))
        );
        solver.add(initial);

        while (ast.getParent(current) != null) {
            current = ast.getParent(current);
            index++;
            
            String operator = current.getOperator().toString();

            IntExpr x_in = ctx.mkIntConst("x_" + (index - 1));
            IntExpr y_in = ctx.mkIntConst("y_" + (index - 1));

            IntExpr x_out = ctx.mkIntConst("x_" + index);
            IntExpr y_out = ctx.mkIntConst("y_" + index);
            
            
            BoolExpr spec = operatorToSpec.get(operator);

            if (spec == null) {
                throw new RuntimeException("Specification for operator " + operator + " not found.");
            }

            BoolExpr transition = (BoolExpr) spec.substitute(
                    new Expr[] { xin, yin, xout, yout },
                    new Expr[] { x_in, y_in, x_out, y_out }
            );
            solver.add(transition);
        }

        IntExpr x_out = ctx.mkIntConst("x_" + index);
        IntExpr y_out = ctx.mkIntConst("y_" + index);
        BoolExpr finalState = ctx.mkAnd(
                ctx.mkEq(x_out, ctx.mkInt(outEx.numOfCols())),
                ctx.mkEq(y_out, ctx.mkInt(outEx.numOfRows()))
        );
        solver.add(finalState);

        return solver.check() == com.microsoft.z3.Status.UNSATISFIABLE; 
    }

}