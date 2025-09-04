# PerformanceCache upsert (Scala + ZIO + Scanamo)

This small project shows how to implement a repository/service for a DynamoDB table `PerformanceCache` using Scanamo and ZIO.

It provides a function to upsert a `PerformanceCache` item, appending to `updated_by_list` and `updated_dttm_list` and conditionally updating `metered_values` and/or `baseline_value` depending on whether they are defined in the input.

## Data model

Partition key: `dispatch_unit_interval_id` (String)

```json
{
  "dispatch_unit_interval_id": "...",
  "metered_values": 100,
  "baseline_value": 300,
  "estimated": false,
  "updated_by_list": ["BASELINE_WORKER", "INTERVAL_WORKER"],
  "updated_dttm_list": [1756888103047, 1756888703047],
  "ttl": 1757551200,
  "aws:rep:deleting": false,
  "aws:rep:updateregion": "us-west-2",
  "aws:rep:updatetime": 1756888103.471004
}
```

Attributes starting with `aws:` are optional in the model and ignored on writes.

## Implementation notes

- Upsert is implemented as a conditional `put` if the item doesn't exist, followed by an `update` that:
  - appends to `updated_by_list` and `updated_dttm_list` (using Scanamo `append`, which automatically wraps with `if_not_exists`),
  - sets `metered_values` / `baseline_value` only when provided,
  - also sets `estimated` and `ttl` when provided.
- Uses the AWS v2 Sync DynamoDB client wrapped in ZIO.

## Try it

1. Ensure AWS credentials and region are configured (e.g., `AWS_REGION=us-west-2`).
2. Create the table in DynamoDB with partition key `dispatch_unit_interval_id` (type `S`). Optionally add TTL on attribute `ttl`.
3. Run:

```bash
sbt run
```

Adjust `Main.scala` for real values.

## Notes

- List appends are atomic per item in DynamoDB. Both lists are updated in a single update expression to keep them in sync.
- If you need strong ordering guarantees across writers, add a condition (e.g., compare-and-swap with a version attribute).
