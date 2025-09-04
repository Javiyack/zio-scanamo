package com.example.perf

import zio._

final class PerformanceCacheServiceLive(repo: PerformanceCacheRepo) extends PerformanceCacheService {
  override def upsert(pc: PerformanceCache, updatedBy: String, updatedAtMillis: Long): ZIO[Any, Throwable, PerformanceCache] =
    repo.upsertAddUpdate(pc, updatedBy, updatedAtMillis)
}

object PerformanceCacheServiceLive {
  val layer: ZLayer[PerformanceCacheRepo, Nothing, PerformanceCacheService] =
    ZLayer.fromFunction(new PerformanceCacheServiceLive(_))
}
