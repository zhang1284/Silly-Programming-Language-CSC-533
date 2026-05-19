# Silly Programming Language (SPL)

An esoteric, custom-built tree-walk interpreter designed as a hands-on exploration of compiler theory, formal grammars, and systems engineering. Built entirely from scratch in **Java**, this project implements a complete language runtime pipeline—from raw text tokenization to Abstract Syntax Tree (AST) evaluation.

Despite its name, **Silly** implements robust core programming language concepts, including dynamic variable scoping, modular sub-routines, and explicit control-flow interruptions.

---

## System Architecture

The interpreter processes source files (like `hw3.txt`) through a classic three-stage execution pipeline:

1. **Lexical Analysis (`Token.java`, `TokenStream.java`)**
   Scans raw source text, strips out whitespace or comments, and emits a sequential stream of strongly-typed lexical tokens.
2. **Syntactic Parsing & AST Generation**
   Consumes tokens to enforce grammatical rules, structurally translating statements and expressions into a tree of strongly-typed executable nodes.
3. **Runtime Execution & Environment (`Interpreter.java`, `MemorySpace.java`, `ScopeRecord.java`)**
   Recursively evaluates the AST components on the fly, maintaining dynamic execution states and scoped runtime memory.

---

## Language Specification

The language features a distinct grammar completely backed by the following object-oriented AST node structure:

### 1. Data Types & Values (`DataValue.java`)
* `IntegerValue` — Signed integer operations.
* `BooleanValue` — Logical conditions (`true` / `false`).
* `StringValue` — Literal text tracking.
* `ListValue` — Array-like collection management.

### 2. Supported Statements & Control Flow
* `Var` — Variable declarations.
* `Assignment` — Dynamic value updates within memory scopes.
* `If` — Conditional branching logic.
* `While` & `Repeat` — Determinate and indeterminate loop constructs.
* `Break` & `Exit` — Explicit control-flow interruption and early exits.
* `Print` — Standard output printing capabilities.
* `Sub` & `Call` — Sub-routine (function) declarations and stack-frame execution.

---

## Code Example

Here is a conceptual example showcasing the structural syntax handled by the interpreter, demonstrating variable assignment, loops, and custom sub-routines:

```spl
# Define a modular sub-routine
sub calculateFactorial
    var n = 5;
    var result = 1;
    
    while n > 0 do
        result = result * n;
        n = n - 1;
        
        # Structural break example
        if n == 0 then
            break;
        end
    end
    
    print "Factorial Result: " + result;
end

# Invoke the sub-routine
call calculateFactorial;
