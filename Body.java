/**
 * Class that represents a control statement body (i.e., a sequence of statements).
 *   @author Dave Reed
 *   @version 1/20/26
 */
import java.util.ArrayList;

public class Body {
    private ArrayList<Statement> stmts;
    
    /**
     * Constructs a a body of statements.
     *   param s the list of statements
     */
    public Body(ArrayList<Statement> s) {
    	this.stmts = new ArrayList<Statement>(s);
    }
    
    /**
     * Exexcutes the body statements in order.
     * 
     * Modified for HW3 to propogate a BREAK status. The statement returns
     * Statement.Status.BREAK, then the scope ends instantly and BREAK is 
     * returned to the caller, while allowing break statements
     * to correctly terminate enclosing loops.
     * 
     *   @return true if an exit occured, else fals
     *   @return BREAK if a break statement was executed
     *   @throws Exception if a runtime error occurs during execution
     */
    public Statement.Status execute() throws Exception {
    	Interpreter.MEMORY.beginScope();
    	for (Statement s: this.stmts) {
            Statement.Status status = s.execute();
    		if (status == Statement.Status.BREAK) {
                Interpreter.MEMORY.endScope();
                return Statement.Status.BREAK;
            }
    	}
    	Interpreter.MEMORY.endScope();
    	
    	return Statement.Status.OK;
    }
    
    /**
     * Converts the body into a String.
     *   @return the string representation
     */
    public String toString() {
    	String msg = "";
    	for (Statement s : this.stmts) {
    		msg += s + "\n";
    	}
    	return msg.trim();
    }
}
