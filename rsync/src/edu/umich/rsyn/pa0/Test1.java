package edu.umich.rsyn.pa0;
import org.rosuda.REngine.Rserve.RserveException;
import edu.umich.rsyn.base.Dataframe;

public class Test1 {

    public static void main(String[] args) throws RserveException {
        // create input dataframe
        Dataframe input = Dataframe.mkDataframe(new String[] { "a", "b", "c" },
                new Object[][] { { "r1", "r2", "r3", }, { 22, 11, 22, }, { 33, 44, 33, }, });
        System.out.println("Input in R: \n" + input.toR() + "\n");

        // create R program
        String rprog = "unite(x,tmp1,1,2)";
        System.out.println("R program: \n" + rprog + "\n");

        // run R program on the input dataframe
        MyInterpreter interp = new MyInterpreter();
        Dataframe output = interp.eval(rprog, input);
        System.out.println("Produced output in R: \n" + output.toR() + "\n");
    }
}
