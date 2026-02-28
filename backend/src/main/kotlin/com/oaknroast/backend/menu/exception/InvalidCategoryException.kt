package com.oaknroast.backend.menu.exception

class InvalidCategoryException(category: String) :
    RuntimeException("Category $category not found") {
}