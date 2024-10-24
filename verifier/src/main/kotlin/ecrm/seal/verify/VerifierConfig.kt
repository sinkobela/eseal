package ecrm.seal.verify

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties("ecmr.seal.verify")
class VerifierConfig {

    lateinit var tsl: Tsl
    var truststore: Truststore? = null

    lateinit var policyUrl: String

    class Tsl {
        lateinit var lotlUrl: String
        lateinit var lotlSignerUrl: List<String>
        var journalEntryUrl: String? = null

        /**
         * Path to the directory where the TSL cache will be stored.
         * If not defined, a temporary directory will be used.
         */
        var cachePath: String? = null
    }

    class Truststore {
        lateinit var url: String
        lateinit var type: String
        var password: String? = null
    }
}
