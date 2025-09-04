package com.example.perf

import zio._
import org.scanamo._
import org.scanamo.generic.auto._
import org.scanamo.syntax._
import software.amazon.awssdk.services.dynamodb.DynamoDbClient

final class DynamoPerformanceCacheRepo(
  client: DynamoDbClient,
  tableName: String = PerformanceCache.tableName
) extends PerformanceCacheRepo {

  private val scanamo = Scanamo(client)
  private val table   = Table[PerformanceCache](tableName)

  /**
    * Upsert a PerformanceCache item and append audit fields.
    * Behavior:
    * - Ensure the item exists (put minimal if missing).
    * - Append to updated_by_list and updated_dttm_list.
    * - Conditionally set metered_values and/or baseline_value when provided.
    */
  override def upsertAddUpdate(
      pc: PerformanceCache,
      updatedBy: String,
      updatedAtMillis: Long
  ): ZIO[Any, Throwable, PerformanceCache] = ZIO.attempt {
    val pk = "dispatch_unit_interval_id" === pc.dispatch_unit_interval_id

  // Build update expression – this will also create the item if it doesn't exist
    val baseAppends = append("updated_by_list", updatedBy) and append("updated_dttm_list", updatedAtMillis)

    val setEstimated = pc.estimated.map(v => set("estimated", v))
    val setMetered   = pc.metered_values.map(v => set("metered_values", v))
    val setBaseline  = pc.baseline_value.map(v => set("baseline_value", v))
    val setTtl       = pc.ttl.map(v => set("ttl", v))

    val updates: List[org.scanamo.update.UpdateExpression] =
      List(Some(baseAppends), setEstimated, setMetered, setBaseline, setTtl).flatten

    val updateExpr = updates.reduceLeft(_ and _)

    // Execute update then fetch the final state
    scanamo.exec(table.update(pk, updateExpr))
    scanamo.exec(table.get(pk)) match {
      case Some(Right(item)) => item
      case Some(Left(err))   => throw new RuntimeException(s"Failed to read item after update: $err")
      case None              => throw new RuntimeException("Item not found after update")
    }
  }
}
