// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_core_infrastructure_monitoring",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_core_infrastructure_monitoring",
      type: .none,
      targets: ["_core_infrastructure_monitoring"]
    )
  ],
  dependencies: [
    .package(
      url: "https://github.com/getsentry/sentry-cocoa.git",
      exact: "9.35.0"
    )
  ],
  targets: [
    .target(
      name: "_core_infrastructure_monitoring",
      dependencies: [
        .product(
          name: "Sentry",
          package: "sentry-cocoa",
          condition: .when(platforms: [.iOS])
        )
      ]
    )
  ]
)
