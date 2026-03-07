package com.oaknroast.backend.savedOrder.exception


class SavedOrderNotFoundException(id: Long) : RuntimeException("Saved order with id $id not found")