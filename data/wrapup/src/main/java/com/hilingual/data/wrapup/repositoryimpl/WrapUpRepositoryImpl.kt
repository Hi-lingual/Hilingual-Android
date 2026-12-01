package com.hilingual.data.wrapup.repositoryimpl

import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.data.wrapup.model.WrapUpDiaryModel
import com.hilingual.data.wrapup.model.WrapUpModel
import com.hilingual.data.wrapup.repository.WrapUpRepository
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class WrapUpRepositoryImpl @Inject constructor() : WrapUpRepository {
    private val mutex = Mutex()
    private val sealedYears = mutableSetOf<Int>()

    // TODO: 연말결산 조회 API가 제공되면 목 데이터를 RemoteDataSource 응답으로 교체한다.
    override suspend fun getWrapUp(year: Int): Result<WrapUpModel> = suspendRunCatching {
        val firstDiary = WrapUpDiaryModel(
            id = 1L,
            date = LocalDate.of(year, 8, 21),
            originalText = "Today I started writing my diary in English. " +
                "I was a little nervous, but I wanted to remember this day. " +
                "Small steps count, and I am proud of taking my first step.",
            imageUrl = null,
        )
        val longestDiary = firstDiary.copy(
            id = 2L,
            date = LocalDate.of(year, 11, 21),
            originalText = List(8) {
                "Today I looked back on the moments that made this year special. " +
                    "Writing helped me notice the small things and express myself with confidence."
            }.joinToString("\n\n"),
        )
        WrapUpModel(
            year = year,
            nickname = "하링이",
            entries = 36,
            letters = 3600,
            longestStreak = 12,
            vocab = 36,
            topPercent = 20,
            hourlyCounts = listOf(4, 2, 1, 0, 0, 1, 2, 5, 8, 4, 1, 0, 2, 1, 0, 2, 3, 1, 2, 5, 9, 7, 6, 4),
            averageTime = LocalTime.of(8, 24),
            latestTime = LocalTime.of(2, 17),
            latestDiary = longestDiary,
            firstDiary = firstDiary,
            longestDiary = longestDiary,
            isTimeCapsuleSealed = mutex.withLock { year in sealedYears },
        )
    }

    // TODO: 봉인 API로 교체하고 서버의 1회 저장 보장과 봉인 여부를 사용한다. 현재 상태는 프로세스 내에서만 유지된다.
    override suspend fun sealTimeCapsule(year: Int, content: String): Result<Unit> = suspendRunCatching {
        require(content.isNotBlank() && content.codePointCount(0, content.length) <= 300)
        mutex.withLock {
            check(year !in sealedYears) { "Time capsule is already sealed" }
            sealedYears.add(year)
        }
        Unit
    }
}
