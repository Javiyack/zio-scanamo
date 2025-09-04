package com.example.perf

import zio._
import org.scanamo._
import org.scanamo.generic.auto._
import org.scanamo.syntax._

final case class PerformanceCache(
  dispatch_unit_interval_id: String,
  metered_values: Option[Long],
  baseline_value: Option[Long],
  estimated: Option[Boolean],
  updated_by_list: List[String],
  updated_dttm_list: List[Long],
  ttl: Option[Long],
  // Pass-through replicated attributes if present. Model them as Options to ignore in writes.
  `aws:rep:deleting`: Option[Boolean] = None,
  `aws:rep:updateregion`: Option[String] = None,
  `aws:rep:updatetime`: Option[Double] = None
)

object PerformanceCache {
  val tableName = "PerformanceCache"

  def minimal(
    id: String,
    updatedBy: String,
    updatedAtMillis: Long,
    ttl: Option[Long] = None
  ): PerformanceCache = PerformanceCache(
    dispatch_unit_interval_id = id,
    metered_values = None,
    baseline_value = None,
    estimated = None,
    updated_by_list = List(updatedBy),
    updated_dttm_list = List(updatedAtMillis),
    ttl = ttl
  )
}

trait PerformanceCacheRepo {
  def upsertAddUpdate(
    pc: PerformanceCache,
    updatedBy: String,
    updatedAtMillis: Long
  ): ZIO[Any, Throwable, PerformanceCache]
}

trait PerformanceCacheService {
  def upsert(pc: PerformanceCache, updatedBy: String, updatedAtMillis: Long): ZIO[Any, Throwable, PerformanceCache]
}
