package edu.umich.rsyn.pa0;

import org.rosuda.REngine.Rserve.RserveException;

import edu.umich.rsyn.base.Dataframe;

import edu.umich.rsyn.base.Interpreter;

public class MyInterpreter {

    public Dataframe eval(String rprog, Dataframe input) throws RserveException {
        // add your code here
        Interpreter interpreter = new Interpreter();
        try {
            Dataframe result = interpreter.eval(rprog, input);
            return result;
        } catch (RuntimeException e) {   
            throw new RuntimeException();
        }
    }

}
