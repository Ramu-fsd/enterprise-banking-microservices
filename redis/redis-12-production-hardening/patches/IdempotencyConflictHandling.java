package com.ram.fintech.platform.transfer;

/**
 * Transaction-boundary pattern, not a drop-in implementation:
 *
 * 1. Execute createTransferOnce(request) in a separate @Transactional bean/method.
 * 2. Let the unique-key violation roll that transaction back completely.
 * 3. In a new read-only transaction, load by (client_id, idempotency_key).
 * 4. Compare canonical request_hash. Return stored result if equal; otherwise HTTP 409.
 *
 * Suggested constraint: UNIQUE (client_id, idempotency_key)
 * Suggested hash: SHA-256 of canonical source account, destination account,
 * normalized amount and currency. Never hash arbitrary JSON property ordering.
 *
 * Keep writer and conflict reader in separate Spring beans (or use TransactionTemplate)
 * so Spring proxy transaction boundaries are actually applied.
 */
public final class IdempotencyConflictHandling {
    private IdempotencyConflictHandling() {}
}
