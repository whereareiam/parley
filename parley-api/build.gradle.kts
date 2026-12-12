plugins {
    id("module-api")
}

description = "Parley's contracts: agents, chats, features, providers and chains, on LangChain4j's chat types."

toolkitPublish {
    artifactId = "parley-api"
}

dependencies {
    api(libs.langchain4j.core)
}
