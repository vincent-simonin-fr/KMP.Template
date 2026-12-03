// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_features_settings",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_features_settings",
      type: .none,
      targets: ["_features_settings"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_features_settings",
      dependencies: [
      ]
    )
  ]
)
