package com.oaknroast.backend.storeInfo.controller

import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import com.oaknroast.backend.storeInfo.exception.InvalidStoreDataException
import com.oaknroast.backend.storeInfo.exception.StoreInfoNotFoundException
import com.oaknroast.backend.storeInfo.service.StoreInfoService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
@RequestMapping("/store-info")
class StoreInfoController(
    private val storeInfoService: StoreInfoService
) {

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping
    fun getStoreInfo(): ResponseEntity<StoreInfoDTO> {
        return try {
            ResponseEntity.ok(storeInfoService.getStoreInfo())
        } catch (e: StoreInfoNotFoundException) {
            ResponseEntity.notFound().build()
        }
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/{id}")
    fun findStoreInfoById(@PathVariable id: Long): ResponseEntity<StoreInfoDTO> {
        return try {
            ResponseEntity.ok(storeInfoService.findStoreInfoById(id))
        } catch (e: StoreInfoNotFoundException) {
            ResponseEntity.notFound().build()
        }
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/opening-hours")
    fun getOpeningHours(): ResponseEntity<String> {
        return try {
            ResponseEntity.ok(storeInfoService.getOpeningHours())
        } catch (e: StoreInfoNotFoundException) {
            ResponseEntity.notFound().build()
        }
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/cashback-rate")
    fun getCashbackRate(): ResponseEntity<BigDecimal> {
        return try {
            ResponseEntity.ok(storeInfoService.getCashbackRate())
        } catch (e: StoreInfoNotFoundException) {
            ResponseEntity.notFound().build()
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    fun addStoreInfo(@RequestBody dto: StoreInfoDTO): ResponseEntity<StoreInfoDTO> {
        return try {
            val created = storeInfoService.addStoreInfo(dto)
            ResponseEntity.status(HttpStatus.CREATED).body(created)
        } catch (e: InvalidStoreDataException) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    fun updateStoreInfo(
        @PathVariable id: Long,
        @RequestBody dto: StoreInfoUpdateDTO
    ): ResponseEntity<StoreInfoDTO> {
        return try {
            val updated = storeInfoService.updateStoreInfo(id, dto)
            ResponseEntity.ok(updated)
        } catch (e: StoreInfoNotFoundException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build()
        } catch (e: InvalidStoreDataException) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/force-open")
    fun forceOpenStore(@PathVariable id: Long): ResponseEntity<StoreInfoDTO> {
        return try {
            val updated = storeInfoService.forceOpenStore(id)
            ResponseEntity.ok(updated)
        } catch (e: StoreInfoNotFoundException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build()
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/force-close")
    fun forceCloseStore(@PathVariable id: Long): ResponseEntity<StoreInfoDTO> {
        return try {
            val updated = storeInfoService.forceCloseStore(id)
            ResponseEntity.ok(updated)
        } catch (e: StoreInfoNotFoundException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build()
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/clear-override")
    fun clearStoreOverride(@PathVariable id: Long): ResponseEntity<StoreInfoDTO> {
        return try {
            val updated = storeInfoService.clearStoreOverride(id)
            ResponseEntity.ok(updated)
        } catch (e: StoreInfoNotFoundException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build()
        }
    }

    @ControllerAdvice
    class GlobalExceptionHandler {

        @ExceptionHandler(StoreInfoNotFoundException::class)
        fun handleNotFound(ex: StoreInfoNotFoundException): ResponseEntity<String> {
            return ResponseEntity(ex.message, HttpStatus.NOT_FOUND)
        }

        @ExceptionHandler(InvalidStoreDataException::class)
        fun handleInvalidData(ex: InvalidStoreDataException): ResponseEntity<String> {
            return ResponseEntity(ex.message, HttpStatus.BAD_REQUEST)
        }
    }
}

