package com.oaknroast.backend.newsFeed.exception

class NewsPostNotFoundException(id: Any) :
    RuntimeException("News Post with id \" $id \" not found")