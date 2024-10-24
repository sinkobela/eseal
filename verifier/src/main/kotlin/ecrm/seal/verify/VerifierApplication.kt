package ecrm.seal.verify

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class EcmrSealApplication {

}

fun main(args: Array<String>) {
    runApplication<EcmrSealApplication>(*args)
}
