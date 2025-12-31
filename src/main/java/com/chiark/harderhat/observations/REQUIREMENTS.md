Observations move in one of the following state flows:

1. DRAFT > PENDING_TRIAGE > ACTION_CREATED > CLOSED
2. DRAFT > CANCELLED
3. DRAFT > PENDING_TRIAGE > CANCELLED
4. DRAFT > PENDING_TRIAGE > ACTION_CREATED > CANCELLED
5. DRAFT > ALREADY_RESOLVED (when resolved=true at submission, skips triage)