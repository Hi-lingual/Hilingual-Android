package com.hilingual.data.wrapup.repositoryimpl

import com.hilingual.core.common.util.suspendRunCatching
import com.hilingual.data.wrapup.datasource.WrapUpRemoteDataSource
import com.hilingual.data.wrapup.dto.response.toModel
import com.hilingual.data.wrapup.model.WrapUpModel
import com.hilingual.data.wrapup.repository.WrapUpRepository
import javax.inject.Inject
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class WrapUpRepositoryImpl @Inject constructor(
    private val remoteDataSource: WrapUpRemoteDataSource,
) : WrapUpRepository {
    private val mutex = Mutex()
    private val sealedYears = mutableSetOf<Int>()

    override suspend fun getWrapUp(year: Int): Result<WrapUpModel> = suspendRunCatching {
        require(year == WRAP_UP_YEAR)
        remoteDataSource.getWrapUp().data!!.toModel(year)
    }

    // TODO: 봉인 API로 교체하고 서버의 1회 저장 보장과 봉인 여부를 사용한다. 현재 상태는 프로세스 내에서만 유지된다.
    override suspend fun sealTimeCapsule(year: Int, content: String): Result<Unit> = suspendRunCatching {
        require(content.isNotBlank() && content.length <= 300)
        mutex.withLock {
            check(year !in sealedYears) { "Time capsule is already sealed" }
            sealedYears.add(year)
        }
        Unit
    }
}

private const val WRAP_UP_YEAR = 2026
