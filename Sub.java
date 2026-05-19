import java.util.ArrayList;
/**
 * A derived class that represents a subroutine declaration statement in the SILLY language.
 * 
 * Syntax: sub Name(param1 param 2 etc....) for example
 *             STATEMENTS
 *         endsub
 * 
 * Executing a Sub statement does NOT run any code and simply stores 
 * the subroutine's parameter list and body in the global MemorySpace
 * this is so it can be called later.
 * 
 * If a subroutine with the same name exists already then a runtime error will be displayed.
 * 
 * @author Hayden Zhang
 * @version 3/21/26
 */

public class Sub extends Statement{
    private Token name; // subroutine's name
    private ArrayList<Token> params;  // ordered list of paramter names
    private Body body;  // body of statements to execute when it's called 

    /**
     * Reads a subroutine declaration from the token stream. 
     * Expected format: sub NAME (param1 param2 etc...) gets ... endsub
     * 
     * @param input the TokenStream to read from
     * @throws Exception if the syntax is malformed
     */

    public Sub(TokenStream input) throws Exception {
        if (!input.next().toString().equals("sub")) {
         throw new Exception ("SYNTAX ERROR: Malformed sub statement");
    }
    // Reads the subroutine name (has to be an identifier)
   this.name = input.next();
   if (this.name.getType() != Token.Type.IDENTIFIER) {
   throw new Exception("SYNTAX ERROR: Expected subroutine name after 'sub'");
}

// Consumes the opening parenthesis
if (!input.next().toString().equals("(")) {
    throw new Exception("SYNTAX ERROR: Expected '(' after subroutine name");
}

// Reads parameter names until the closing parenthesis
this.params = new ArrayList<Token>();
while (!input.lookAhead().toString().equals(")")) {
    Token param = input.next();
    if (param.getType() != Token.Type.IDENTIFIER) {
        throw new Exception("SYNTAX ERROR: Expected parameter name, found: " + param);
    }
    this.params.add(param);
}
input.next(); // consumes the closing parenthesis ")"

// Consumes the keyword does which begins the body
if (!input.next().toString().equals("does")) {
    throw new Exception("SYNTAX ERROR: Expected 'does' after parameter list");
}

// Reads all statements in the body until it hits "endsub"
ArrayList<Statement> stmts = new ArrayList<Statement>();
while (!input.lookAhead().toString().equals("endsub")) {
    stmts.add(Statement.getStatement(input));
}
this.body = new Body(stmts);
input.next();
}

/**
 * Executes the sub declaration by storing the subroutine in the MemorySpace class. 
 * It does not execute the body but rather it saves it for later use by the Call command. 
 * 
 * @return Statement.Status.OK if stored successfully
 * @throws Exception if a subroutine name already exists (throws runtime error)
 */
@Override
public Statement.Status execute() throws Exception {

    // Prevents redefining an already existing subroutine
    if (Interpreter.MEMORY.isSubDefined(this.name)) {
        throw new Exception("RUNTIME ERROR: Subroutine '" + this.name + "' is already defined.");
    }

    // Stores the subroutine's paramter list and body into the global memory space in MemorySpace.java.
    Interpreter.MEMORY.storeSub(this.name, this.params, this.body);
    return Statement.Status.OK;

}

/**
 * Returns the string representation of my sub declaration.
 * 
 * @return formatted sub...endsub block as a String
 */

@Override
public String toString() {
    // Builds the parameter list as space separated names
    String paramStr = "";
    for (Token p :  this.params) {
        paramStr += p + " "; 
    }
    paramStr = paramStr.strip(); 
    return "sub " + this.name + "(" + paramStr + ") does" + Statement.indent("\n" + this.body) + "\n endsub";
}
}



