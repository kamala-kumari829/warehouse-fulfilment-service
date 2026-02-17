# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
Yes, I would refactor to use a consistent approach. Currently, Store and Product use direct Panache entity methods (Store.listAll(), Product.findById()), while Warehouse uses a repository pattern with PanacheRepository. To maintain consistency and make the codebase easier to understand and maintain, I would standardize on the repository pattern for all entities, as it provides better separation of concerns and testability.

----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
**Pros of OpenAPI generation:**
1. Contract-first development ensures API consistency
2. Automatic client SDK generation
3. Better documentation and validation
4. Easier to maintain API contracts

**Cons:**
1. Less flexibility in implementation
2. Generated code might not be optimal
3. Additional complexity in build process

**Pros of direct coding:**
1. Full control over implementation
2. Faster for simple APIs
3. Easier to customize and optimize

**Cons:**
1. Risk of inconsistency between implementation and documentation
2. Manual maintenance of contracts

My choice would depend on the API complexity and team size. For complex, public APIs, I'd use OpenAPI for better maintainability. For internal, simple APIs, direct coding is fine. In this project, since the APIs are similar, I'd consider using OpenAPI for all to ensure consistency.

----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
I would prioritize:
1. Unit tests for business logic (use cases, domain models)
2. Integration tests for API endpoints
3. Focus on happy paths and critical edge cases

Types of tests:
1. Unit tests with mocks for isolated logic
2. Integration tests with in-memory database
3. API contract tests

To ensure coverage:
1. Use code coverage tools (JaCoCo)
2. Require minimum coverage thresholds in CI
3. Regular code reviews focusing on test quality
4. Test-driven development for new features

With time constraints, I'd focus on testing the core business rules and validations first, then expand to edge cases. Automated CI/CD with coverage reporting would help maintain quality over time.