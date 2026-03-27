# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**

The core challenge in cost allocation across Warehouses and Stores is that costs are often shared and indirect — a single warehouse may serve multiple stores, and a single transportation run may carry products for different stores or product lines. Without clear ownership boundaries, costs get averaged or arbitrarily split, which distorts profitability analysis per store or per location.

Key considerations I would raise:

**What is the granularity we need?** Do we track costs at the Warehouse level, the Store level, or down to the individual Product-Store-Warehouse assignment? In this domain, since a Warehouse can serve multiple Stores and up to 5 product types, cost attribution at the assignment level gives the most accurate picture, but also adds the most complexity.

**How do we handle shared overhead?** A warehouse at a given location with a defined max capacity may only be partially utilized. Fixed overhead (rent, utilities) should be allocated proportionally by capacity utilization, not split equally. The `capacity` and `stock` fields already tracked in the `Warehouse` entity are a natural basis for this allocation.

**What triggers a cost event?** In this system, key cost events are: warehouse creation, product assignment to a store-warehouse pair, warehouse replacement (which involves both archiving and creation), and stock movements. Each of these should generate a cost record tied to the relevant entity IDs.

**Historical cost preservation**: When a Warehouse is replaced (archived and a new one created with the same Business Unit Code), the cost history of the old warehouse must remain queryable. This is partially supported by the `archivedAt` timestamp — but a dedicated cost ledger tied to the warehouse's lifecycle period would be needed for accurate historical reporting.

A practical first step would be to introduce a cost event log table recording (warehouseId, storeId, productId, costType, amount, timestamp), giving full traceability without modifying the core domain entities.

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**

The first step is visibility — you cannot optimize what you cannot measure. I would start by establishing baseline metrics per location: cost per unit stored, cost per fulfilled store, and capacity utilization rate per warehouse.

**Strategies I would consider:**

**1. Capacity utilization optimization**: The system enforces a max number of warehouses per location and a max total capacity. If a location has two warehouses both running at low utilization, consolidating into one via the replace operation reduces fixed overhead significantly. The data to drive this decision — `stock`, `capacity`, `location` — is already in the model.

**2. Assignment consolidation**: Each store can be served by up to 3 warehouses and each product by up to 2 warehouses per store. Over time, these assignments can fragment, causing redundant transport routes. Periodically reviewing assignments to minimize the number of distinct warehouses serving a single store reduces transportation cost.

**3. Location-based routing**: Products assigned from a geographically closer Warehouse to a Store have lower transport costs. Surfacing the `location` field in cost reports would allow identifying cases where a store is being served by a distant warehouse when a closer one has available capacity.

**Prioritization approach**: I would rank strategies by impact × ease of implementation. Capacity consolidation has high impact and is straightforward to model given existing data. Assignment consolidation requires analytical queries on the junction table but no schema changes. Location-based routing optimization requires enriching the Location entity with distance data, making it a longer-term initiative.

**Implementation path**: Start with read-only analytics to identify the worst offenders. Then use the existing replace workflow to consolidate underutilized warehouses. Finally, surface optimization suggestions within the warehouse creation and assignment flows themselves.

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**

This codebase already demonstrates a sound pattern for external integration — the `LegacyStoreManagerGateway` notifies a downstream system after every store change using `@Observes(during = TransactionPhase.AFTER_SUCCESS)`, guaranteeing that only committed data is propagated. This same pattern is exactly what I would apply for financial system integration.

**Why the AFTER_SUCCESS pattern matters here**: If cost events are sent before the underlying transaction commits, the financial system may receive data for a warehouse that was never actually persisted due to a rollback. This leads to ghost cost entries that are hard to reconcile. The transactional event pattern eliminates this risk.

**Key integration points I would define:**
- Warehouse created → send cost centre creation event to financial system
- Warehouse archived → close the cost centre, record end date
- Warehouse replaced → close old cost centre, open new one, preserve linkage for historical reporting via shared Business Unit Code
- Product-Store-Warehouse assignment created/removed → update cost allocation rules in financial system

**Synchronization concerns**: Financial systems often have their own transaction boundaries and may be temporarily unavailable. I would use an outbox pattern: write the integration event to a local `financial_event_outbox` table within the same database transaction as the domain change, then have a separate process deliver it to the financial system with retry logic. This decouples availability concerns without risking data loss or duplication.

**Correlation key**: The `businessUnitCode` on a Warehouse is the natural correlation key between our system and the financial system — it is stable across replacements in terms of business unit identity, while the `archivedAt` timestamp separates the two physical warehouse records in the lifecycle.

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**

Budgeting in fulfillment is fundamentally about predicting resource consumption — how much capacity will be needed, at which locations, serving which stores. The current data model already captures the structural inputs needed: warehouse capacity, stock levels, location constraints, and store-product-warehouse assignments.

**What I would take into account when designing a budgeting system:**

**1. Capacity headroom tracking**: The gap between `capacity` and `stock` per warehouse, aggregated by location, gives a real-time picture of available headroom. Trending this over time reveals whether a location is approaching its `maxCapacity` limit, triggering a budget need for a new warehouse or a replacement with higher capacity.

**2. Constraint-driven forecasting**: The business rules (max warehouses per location, max product types per warehouse, max warehouses per store) act as hard ceilings on growth. A forecasting model must treat these as constraints, not just inputs. If a store is already served by 3 warehouses and demand is growing, the only options are to expand capacity in existing warehouses or seek a new location — both have direct budget implications that need to be surfaced early.

**3. Cost per lifecycle period**: Since warehouses have a clear lifecycle (created → active → archived/replaced), cost per warehouse can be computed for each lifecycle period using the `createdAt` and `archivedAt` timestamps. This feeds directly into forecasting the cost of future replacements, which is a regular and predictable operational event.

**4. Scenario planning**: The replace operation is a natural unit for "what-if" analysis — for example, "what would it cost to replace MWH.001 with a warehouse of double the capacity at a different location?" The model already validates these scenarios at creation time (location validity, capacity limits, stock matching), so the same rules can drive budget scenario simulations.

I would design the forecasting system as a separate read model, fed by the same domain events used for financial integration, keeping it decoupled from the transactional system.

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**

The warehouse replacement operation is one of the most cost-sensitive in this domain, and the current implementation handles it carefully: the old warehouse is archived (with `archivedAt` set) and the new warehouse is created with the same Business Unit Code. Both records coexist in the database, linked by `businessUnitCode`, enabling full lifecycle cost tracking across the transition.

**Why preserving cost history matters:**

First, compliance and auditing require that cost records can be traced to the physical entity that incurred them. Archiving rather than deleting ensures historical cost queries remain valid indefinitely. Deleting the old record would create unreconcilable gaps in the financial ledger.

Second, the replacement decision itself should be informed by the cost history of the old warehouse. If the old warehouse operated at high cost per unit stored (low utilization, high overhead), the business case for replacement is stronger. If it was cost-efficient, the replacement needs a clear justification — such as expansion of capacity or a better location for transport.

Third, the carry-over stock constraint in the replacement operation — new warehouse capacity must accommodate the old warehouse's stock, and stock must match exactly — has a direct cost benefit: there is no expensive stock migration or rebalancing required. The cost transition is clean and immediate.

**Budget control considerations I would apply:**

- Before approving a replacement, compare the projected cost per unit of the new warehouse against the historical average of the old one. The replacement should demonstrate a measurable improvement to justify the transition cost.
- The location of the new warehouse in a replacement does not have to match the old one — the system allows any valid location. A location change triggers transport cost recalculation for all stores currently assigned to that Business Unit Code, which must be included in the budget impact assessment.
- The maximum capacity constraint per location means that even if the business wants a much larger replacement warehouse, the location ceiling may block it. Budget forecasts must account for this hard constraint upfront to avoid planning for a warehouse that cannot legally be created.

In summary, preserving cost history tied to the archived warehouse record, and modelling the replacement as two linked lifecycle entries under the same Business Unit Code, gives the company both the audit trail and the analytical foundation needed for cost-controlled warehouse evolution over time.

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
