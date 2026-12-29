package com.fototeka.recommendation.web.request

import jakarta.validation.constraints.Size

data class RecordDisplayRequest(@field:Size(min = 1, max = 3) val recommendationIds: Set<Long>)
