package com.example.perf

import zio._
import software.amazon.awssdk.services.dynamodb.DynamoDbClient
import software.amazon.awssdk.regions.Region

object Main extends ZIOAppDefault {
  def dynamoClient: ZIO[Scope, Throwable, DynamoDbClient] =
    ZIO.fromAutoCloseable(ZIO.attempt(DynamoDbClient.builder().region(Region.US_WEST_2).build()))

  override def run: ZIO[Any, Throwable, Unit] = ZIO.scoped {
    for {
      client <- dynamoClient
  repo    = new DynamoPerformanceCacheRepo(client)
      svc     = new PerformanceCacheServiceLive(repo)
      updated <- svc.upsert(
                  PerformanceCache(
                    dispatch_unit_interval_id = "a8db...",
                    metered_values = Some(100L),
                    baseline_value = None,
                    estimated = Some(false),
                    updated_by_list = Nil,
                    updated_dttm_list = Nil,
                    ttl = Some(1757551200L)
                  ),
                  updatedBy = "INTERVAL_WORKER",
                  updatedAtMillis = java.lang.System.currentTimeMillis()
                )
      _ <- zio.Console.printLine(s"Updated item: $updated")
    } yield ()
  }
}
