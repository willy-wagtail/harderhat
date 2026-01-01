Observations move in one of the following state flows:

1. DRAFT > PENDING_TRIAGE > ACTION_CREATED > CLOSED
2. DRAFT > CANCELLED
3. DRAFT > PENDING_TRIAGE > CANCELLED
4. DRAFT > PENDING_TRIAGE > ACTION_CREATED > CANCELLED
5. DRAFT > ALREADY_RESOLVED (when resolved=true at submission, skips triage)

Observation evidence is handled as follows:

1. User creates draft observation to get observation id
2. User uploads evidence with observation id + gets evidence id on successful upload
3. Uploads evidence is tracked in an evidence db table, the actual file is stored in an external S3/disk/tbd solution
4. User submits the observation with those evidence IDs.
5. Validate evidence IDs exist before submitting
