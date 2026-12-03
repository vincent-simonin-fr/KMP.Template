// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_features_search",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_features_search",
      type: .none,
      targets: ["_features_search"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_features_search",
      dependencies: [
      ]
    )
  ]
)
