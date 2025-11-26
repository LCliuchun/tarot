package cn.aiyo.fne.tarot.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

interface KtHttpRequest {
    companion object{
        private const val TAG = "KtHttpRequest"
    }
    val mainScope: CoroutineScope
        get() = MainScope()

    fun <T> launchStart(
            block: suspend CoroutineScope.() -> T,
            success: (T?) -> Unit,
            error: (Exception) -> Unit = {},
            pre: () -> Unit = {},
            complete: () -> Unit = {}
    ) {
        mainScope.launch {
            try {
                if(isActive) {
                    pre()
                }
                val result = withContext(Dispatchers.IO) {
                    if(isActive) {
                        block()
                    }else {
                        null
                    }
                }
                if(isActive) {
                    success(result)
                }
            } catch (e: Exception) {
                if(isActive) {
                    try {
                        error(e)
                    } catch (e: Exception) {
                        Logger.e(TAG,"${javaClass.simpleName}_error()_errMsg=${e.message}")
                    }
                }
            } finally {
                if(isActive) {
                    try {
                        complete()
                    } catch (e: Exception) {
                        Logger.e(TAG,"${javaClass.simpleName}_complete()_errMsg=${e.message}")
                    }
                }
            }
        }
    }
    fun launchCancel(){
        mainScope.cancel()
    }

    fun <T> runOnSuspend(
        block: suspend CoroutineScope.() -> T,
        error: (Exception) -> Unit = {}
    ) {
        mainScope.launch {
            try {
                block()
            } catch (e: Exception) {
                error(e)
            }
        }
    }
}