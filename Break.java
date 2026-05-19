/**
 * A Derived class that represents a break statement in the SILLY language.
 * This is connected to the Statement class.
 * 
 * Executes a break statement terminates an enclosing while or repeat loop
 * by returning Statement.Status.BREAK to calling the loop's execute method.
 * 
 * Result: (Syntax: break)
 * 
 * If the token is not a break, a syntax exception is thrown.
 * 
 * @author Hayden Zhang
 * @version 2/26/26
 */

public class Break extends Statement {
   public Break(TokenStream tokens) throws Exception {
       if(!tokens.hasNext()) {
          throw new Exception("SYNTAX ERROR: expected 'break'");
       }

       // Adjusting this depending what my Token API is.
       // Option A: tokens.next().toString().equals("break")
       // Option B: tokens.peek().toString().equals("break"), then tokens.next()

       Token t = tokens.next();
       if (!t.toString().equals("break")) {
           throw new Exception("SYNTAX ERROR: expected 'break'");
       }
    
   }
   @Override
   public Statement.Status execute() throws Exception{
    return Statement.Status.BREAK;
   }
   @Override
   public String toString() {
    return "break";
   }
    
}
