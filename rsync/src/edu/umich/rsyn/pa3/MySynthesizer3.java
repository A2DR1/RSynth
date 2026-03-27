package edu.umich.rsyn.pa3;

import org.rosuda.REngine.Rserve.RserveException;

import java.util.LinkedList;
import java.util.HashSet;
import java.util.Set;

import edu.umich.rsyn.base.AST;
import edu.umich.rsyn.base.ASTNode;
import edu.umich.rsyn.base.CFG;

public class MySynthesizer3 extends Synthesizer3 {

    public MySynthesizer3(CFG cfg) throws RserveException {
        super(cfg);
    }

    @Override
    protected int computeAstCost(AST ast) {
        // add your code here
        int weight = 0;

        // record visited operators to detect repeated operators
        Set<String> visitedOperators = new HashSet<>();
        // current level in the AST
        int level = 0;

        // traverse the AST in level order
        LinkedList<ASTNode> worklist = new LinkedList<>();

        ASTNode root = ast.getRoot();
        worklist.add(root);

        while (!worklist.isEmpty()) {
            int len = worklist.size();
            level++;
            // traverse all nodes in the current level
            for (int i = 0; i < len; i++) {
                ASTNode current = worklist.removeFirst();
                // if the current node is a hole, skip it
                if (current.isHole()) {
                    continue;
                } 
                // get the symbol of the current node
                String symbol = current.getSymbol();

                // if the symbol is an operator 
                if (this.cfg.getProductions(symbol) != null){
                    if (visitedOperators.contains(current.getSymbol())) {
                        weight += level;
                    }
                    else visitedOperators.add(current.getSymbol());
                }

                // add the children of the current node to the worklist
                ASTNode[] children = ast.getChildren(current);
                // use a set to detect repeated symbols among the children
                Set<String> childSymbols = new HashSet<>();
                for (ASTNode child : children) {
                    // if the child is a hole, skip it
                    if (child.isHole()) {
                        continue;
                    }
                    
                    String childSymbol = child.getSymbol();
                    if (childSymbols.contains(childSymbol)) {
                        weight += level;
                    }
                    worklist.addLast(child);
                }
            }
        }

        return weight;
    }

}
