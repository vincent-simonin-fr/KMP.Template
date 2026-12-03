// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_features_home",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_features_home",
      type: .none,
      targets: ["_features_home"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_features_home",
      dependencies: [
      ]
    )
  ]
)
