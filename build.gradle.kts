import com.github.jk1.license.filter.DependencyFilter
import com.github.jk1.license.filter.SpdxLicenseBundleNormalizer
import com.github.jk1.license.render.InventoryMarkdownReportRenderer
import com.github.jk1.license.render.ReportRenderer

plugins {
    alias(libs.plugins.license)
}

licenseReport {
    renderers = arrayOf<ReportRenderer>(InventoryMarkdownReportRenderer())
    filters = arrayOf<DependencyFilter>(SpdxLicenseBundleNormalizer())
    allowedLicensesFile = File("$projectDir/allowed-licenses.json")
}
