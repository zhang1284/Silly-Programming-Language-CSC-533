import java.util.Stack;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Class that defines the memory space for the SILLY interpreter.
 *   @author Dave Reed (edited by Hayden Zhang)
 *   @version 1/20/26
 */
public class MemorySpace {
    private Stack<ScopeRecord> runtimeStack;
    private ArrayList<String> heapSpace;

    /**
     * HW4: Maps subroutine names to their parameter lists and bodies
     */
    private HashMap<String, ArrayList<Token>> subParams;
    private HashMap<String, Body> subBodies;

    /**
     * Constructs an empty memory space.
     */
    public MemorySpace() {
        this.runtimeStack = new Stack<ScopeRecord>();
        this.runtimeStack.push(new ScopeRecord(null));
        this.heapSpace = new ArrayList<String>();
    
    /**
     * HW4: Initialize subroutine storage
     */
    this.subParams = new HashMap<String, ArrayList<Token>>();
    this.subBodies = new HashMap<String, Body>();
    }


    
    /**
     * Adds a new scope to the top of the runtime stack (linked to previous top).
     */
    public void beginScope() {
    	this.runtimeStack.push(new ScopeRecord(this.runtimeStack.peek()));
    }

    /** 
     * HW4: Adds a new ISOLATED scope to the runtime stack with no parent link. 
     * This is used for subroutine calls - the subroutine cannot see any caller variables. 
     * All of this enforces the independent scope rule described in the assignment. 
     */
    public void beginIsolatedScope() {
        this.runtimeStack.push(new ScopeRecord(null));
    }
    
    /**
     * Removes the current scope from the top of the runtime stack.
     */
    public void endScope() {
    	this.runtimeStack.pop();
    }   	

    /**
     * Declares a variable in local scope (without storing an actual value).
     *   @param variable the variable to be declared
     */
    public void declareVariable(Token variable) {
        this.runtimeStack.peek().storeInScope(variable, null);
    }
    
    /** 
     * Determines if a variable is already declared.
     * @param variable the variable to be found
     * @return true if it is declared and/or assigned; else, false
     */
    public boolean isDeclared(Token variable) {
    	return (this.findScopeinStack(variable) != null);
    }

    /**
     * Q4
     * Determines if a variable is declared in the CURRENT scope only. 
     * @param variable the variable to be found
     * @return true if it is declared in the current scope; else, false
     */
    public boolean isLocal(Token variable) {
        return this.runtimeStack.peek().declaredInScope(variable);
    }

    /**
     * Stores a variable/value in the runtime stack.
     *   @param variable the variable name
     *   @param val the value to be stored under that name
     */
    public void storeValue(Token variable, DataValue val)  {
    	this.findScopeinStack(variable).storeInScope(variable, val);
    }
    
    /**
     * Determines the value associated with a variable in memory.
     *   @param variable the variable to look up
     *   @return the value associated with that variable
     */      
    public DataValue lookupValue(Token variable) {
    	return this.findScopeinStack(variable).lookupInScope(variable);
    }
    
    /**
     * Stores a string value in the heap (if not already stored), returns its index.
     * @param str the string being added
     * @return its index in the heap list
     */
    public int heapStore(String str) {
    	for (int i = 0; i < heapSpace.size(); i++) {
    		if (str.equals(heapSpace.get(i))) {
    			return i;
    		}
    	}
    	heapSpace.add(str);
    	return heapSpace.size()-1;
    }
    
    /**
     * Look up a string value in the heap.
     * @param index the index in the heap list
     * @return the string value stored at that index
     */
    public String heapLookup(int index) {
    	return heapSpace.get(index);
    }

    /** 
     * HW4: Checks whether the subroutine with the name given is defined. 
     * This is used to detec redefinition errors, and detecs alls to undefined subroutines. 
     * 
     * @param name the subroutine name token
     * @return true if this subroutine is already stored in the memory.
     */
    public boolean isSubDefined(Token name) {
        return this.subParams.containsKey(name.toString());
    }

    /**
     * HW4: Stores a subroutine's paramter list and body under a given name.
     * Called by Sub.executer() when a subroutine declaration is processed.
     * 
     * Sub.java calls storeSub(), without it the code would not compile.
     * 
     * @param name the subroutine name token
     * @param params the ordered list of parameter name tokens
     * @param body the Body containing the subroutine's statements
     */
    public void storeSub(Token name, ArrayList<Token> params, Body body) {
        this.subParams.put(name.toString(), params);
        this.subBodies.put(name.toString(), body);
    }

    /**
     * HW4: Retrieves the parameter list for a previous defined subroutine.
     * Called by Call.execute() to know how many parameters to bind 
     * 
     * @param name the subroutine name token
     * @return the ordered list of parameter name tokens 
     */
    public ArrayList<Token> getSubParams(Token name) {
        return this.subParams.get(name.toString());
    }

    /** 
     * HW4: Retrieves the body for a previously defined subroutine. 
     * Called by Call.execute() to execute the subroutines statements
     * 
     * @param name the subroutine name token
     * @return the Body of the subroutine
     */
    public Body getSubBody(Token name) {
        return this.subBodies.get(name.toString());
    }
 
    /////////////////////////////////////////////////////////////////////////////
    
    /**
     * Locates the Scope in the stackSegment that contains the specified variable.
     * @param variable the variable being searched for
     * @return the Scope containing that variable
     */
    private ScopeRecord findScopeinStack(Token variable) {
    	ScopeRecord stepper = this.runtimeStack.peek();
    	while (stepper != null && !stepper.declaredInScope(variable)) {
    		stepper = stepper.getParentScope();
    	}
    	return stepper;
    }
}
