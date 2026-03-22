package com.oaknroast.backend.storeInfo.exception

class StoreInfoNotFoundException(id: Long) : RuntimeException("Store with id $id not found")