/**
 * Repeat.java represents a repeat statement in the SILLY language.
 * A repeat statement evaluates an expression to determinee how many times
 * to execute its body.
 * 
 * The expression must evaluate to an integer value, and the body statement 
 * gets executed multiple times. 
 * 
 * Modified in HW3:
 *  - Uses a Body Object instead of just a single statement to support multiple statements in the 
 *  repeat body, consisten with my While class.
 *  
 *  - Reads all statements until 'endrepeat' occurs during parsing.
 *  - Handles Statemnt.Status.Break properly with it being returned through my body,
 *  then terminates the loop early when a break does occur.
 *  - Removed manual beginScope & endScope calls since the Body handles the scoping.
 * 
 *  Expression evaluates to an INTEGER runtime exception occurs when not an INTEGER.
 * 
 * @author Hayden Zhang
 * @version 2/26/26
 * 
 * Q5: Derived class that represents a repeat statement in the SILLY language.
 * 
 */
import java.util.ArrayList;

public class Repeat extends Statement {
    
    private Expression test;
    private Body body;

    /**
     * Reads a repeat statement from the specified TokenStream.
     */
    public Repeat(TokenStream input) throws Exception {
        // expected repeat
        if (!input.next().toString().equals("repeat")) {
            throw new Exception("SYNTAX ERROR: malformed repeat statement");
        }
        // reading and testing the expression
        this.test = new Expression(input);
        // expect "times"
        if (!input.next().toString().equals("times")) {
            throw new Exception("SYNTAX ERROR: missing 'times' in repeat");
        }
        
        // reads multiple statements like the While class
        ArrayList<Statement> stmts = new ArrayList<Statement>();
        while (!input.lookAhead().toString().equals("endrepeat")) {
            stmts.add(Statement.getStatement(input));
        }
        // Parsing body of the loop
        this.body = new Body(stmts);
        input.next();

       
    }
    



    /**
     * Executes the repeat statement.
     */
    public Statement.Status execute() throws Exception {
        DataValue val = this.test.evaluate();
         
        if (val.getType() != DataValue.Type.INTEGER) {
            throw new Exception("RUNTIME ERROR: repeat expression must evaluate to INTEGER");
        }

        int times = (Integer) val.getValue();
        
        for (int i = 0; i < times; i++) {
            Interpreter.MEMORY.beginScope();
  
            Statement.Status result = this.body.execute();

            if (result == Statement.Status.BREAK) {
                break;
            }
        }
        return Statement.Status.OK;

    }
    public String toString() {
        return "repeat " + this.test + " times\n" + this.body + "endrepeat";
    }
    
}
