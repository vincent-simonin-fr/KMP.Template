// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_features_live",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_features_live",
      type: .none,
      targets: ["_features_live"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_features_live",
      dependencies: [
      ]
    )
  ]
)
