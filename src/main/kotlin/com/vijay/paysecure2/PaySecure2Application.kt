package com.vijay.paysecure2

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class PaySecure2Application

fun main(args: Array<String>) {
    runApplication<PaySecure2Application>(*args)
}
