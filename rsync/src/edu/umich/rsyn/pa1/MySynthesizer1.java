package edu.umich.rsyn.pa1;

import java.util.LinkedList;

import org.rosuda.REngine.Rserve.RserveException;

import edu.umich.rsyn.base.AST;
import edu.umich.rsyn.base.ASTNode;
import edu.umich.rsyn.base.CFG;
import edu.umich.rsyn.base.Dataframe;
import edu.umich.rsyn.base.Production;

public class MySynthesizer1 extends Synthesizer1 {

    public MySynthesizer1(CFG cfg) throws RserveException {
        super(cfg);
        this.bound = 4;
    }

    @Override
    public AST search(Dataframe inEx, Dataframe outEx, LinkedList<AST> worklist) {
        // add your code here
        // implement top down search algorithm
        // two helper functions: 1. selectOpenNode in Synthesizer, 2. expand in AST

        AST ast = worklist.removeFirst();
        ASTNode openNode = selectOpenNode(ast);

        if (openNode == null) {
            Dataframe outres = this.interp.eval(ast, inEx);
            if (outEx.equals(outres)) {
                return ast;
            }

        } else {
            if (ast.numOfOperators() >= this.bound) {
                return null;
            }
            // expand the open node
            String symbol = openNode.getSymbol();
            Production[] productions = cfg.getProductions(symbol);
            for (Production p : productions) {
                AST newAst = ast.expand(openNode, p);
                worklist.addLast(newAst);
            }
        }
        
        return null;
    }

}
