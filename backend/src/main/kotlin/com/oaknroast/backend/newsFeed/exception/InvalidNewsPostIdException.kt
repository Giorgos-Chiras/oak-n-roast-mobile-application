package com.oaknroast.backend.newsFeed.exception

class InvalidNewsPostIdException(id: String?) :
    RuntimeException("ID \"$id\" is not a valid NewsPost id")