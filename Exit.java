/**
 * Derived class that represents an exit statement in the SILLY langauge.
 * 
 * Syntax: exit
 * 
 * An exit statement signals the enclosing subroutine to stop executing immediately. 
 * This is similar to how a break statement stops an enclosing loop. 
 * This works by returning the Statement.Status.EXIT, which propagates up through the Body and nest loops.
 * At the end it is caught and consumed by the Call.execute() method. 
 * 
 * Statement.Status.EXIT is already defined in Statement.java, just as the Statement.Status.BREAK was used for the Break class in HW3.
 * 
 * @author Hayden Zhang
 * @version 3/21/26
 */
public class Exit extends Statement {
    /**
     * Reads an exit statement from the token stream 
     * 
     * The Expected formatis : exit
     * @param input the TokenStream to read from 
     * @throws Exception if "exit" keywor is not found
     */
    public Exit(TokenStream input) throws Exception {
        // Consumes and validates the key word exit
        Token t = input.next();
        if (!t.toString().equals("exit")) {
            throw new Exception("SYNTAX ERROR: Expected 'exit', found: " + t);
            }
                                    
        }
                                    
        /** 
        * This executes the exit statement by returning EXIT status.
        * This causes the enclosing subroutine to stop immediately.
        * Call.execute() catches the status and treats it as a normal subroutine return.
        * 
        * @return Statement.Status.EXIT 
        */
       @Override
       public Statement.Status execute() throws Exception {
           return Statement.Status.EXIT;
       }

       /**
        * Returns the string representation of this exit statement.
        * 
        * @return "exit"
        */
       @Override
       public String toString() {
        return "exit";
       }


    
}
