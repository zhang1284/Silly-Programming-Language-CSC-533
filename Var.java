/**
 * Derived class that represents a variable declaration+assignment in the SILLY language.
 *   @author Dave Reed (edited by Hayden Zhang)
 *   @version 1/20/26
 */
public class Var extends Statement {
	private Token vbl;
    private Assignment assign;
    
    /**
     * Reads in a variable declaration+assignment from the specified TokenStream.
     *   @param input the stream to be read from
     */
    public Var(TokenStream input) throws Exception {
    	if (!input.next().toString().equals("var")) {
	        throw new Exception("SYNTAX ERROR: Illegal variable declaration (must begin with 'var').");
    	}
    	this.vbl = input.lookAhead();
    	if (this.vbl.getType() != Token.Type.IDENTIFIER) {
    		throw new Exception("SYNTAX ERROR: Illegal variable declaration (" + this.vbl + ").");
    	}
    	this.assign = new Assignment(input);
    }
    
    /**
     * Q4: Executes the current variable declaration+assignment statement.
     */
    public Statement.Status execute() throws Exception {
    	if (Interpreter.MEMORY.isLocal(this.vbl)) {
            throw new Exception("RUNTIME ERROR: variable " + this.vbl + " already declared in this scope");
        }
        Interpreter.MEMORY.declareVariable(this.vbl);
        this.assign.execute();
        
        return Statement.Status.OK;
    }
    
    /**
     * Converts the current variable declaration+assignment statement into a String.
     *   @return the String representation of this statement
     */
    public String toString() {
        return "var " + this.assign;
    }
}

