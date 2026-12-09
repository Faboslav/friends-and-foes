import java.nio.charset.StandardCharsets
import java.nio.file.Files

plugins {
	id("java")
	id("idea")
	id("multiloader-common")
}

val commonJava: Configuration by configurations.creating {
    isCanBeResolved = true
}
val commonResources: Configuration by configurations.creating {
    isCanBeResolved = true
}

dependencies {
    val commonPath = common.hierarchy.toString()
	compileOnly(project(path = commonPath))
    commonJava(project(path = commonPath, configuration = "commonJava"))
    commonResources(project(path = commonPath, configuration = "commonResources"))
}

tasks {
    compileJava {
        dependsOn(commonJava)
        source(commonJava)
    }

    processResources {
        dependsOn(commonResources)
        from(commonResources)
        includeEmptyDirs = false

		if (project.stonecutterBuild.eval(commonMod.mc, ">=26.1")) {
			// Beekeeper trades
			eachFile {
				if (relativePath.pathString.contains("global_loot_modifiers")) {
					exclude()
				}
			}
		}

		if (project.stonecutterBuild.eval(commonMod.mc, "<=1.21.11")) {
			// Beekeeper trades
			eachFile {
				if (relativePath.pathString.contains("villager_trade") || relativePath.pathString.contains("trade_set")) {
					exclude()
				}
			}
		}

		if (project.stonecutterBuild.eval(commonMod.mc, "<1.21.5")) {
			exclude("**/test_instance/**")
		}

		if (project.stonecutterBuild.eval(commonMod.mc, ">=1.21.9")) {
			// Copper Golem directory (for example sounds)
			eachFile {
				if (relativePath.pathString.contains("copper_golem")) {
					exclude()
				}
			}

			// Copper Golem resources
			filesMatching("**/*copper_golem*") {
				exclude()
			}

			exclude("**/ancient_city/**")

			// Lightning Rod resources
			filesMatching("**/*lightning_rod*") {
				exclude()
			}

			filesMatching("**/*player_illusion*") {
				exclude()
			}
		}

		if (project.stonecutterBuild.eval(commonMod.mc, "<1.21.4")) {
			// Pale Oak resources
			filesMatching("**/*pale_oak*") {
				exclude()
			}

			filesMatching("**/*resin_trim*") {
				exclude()
			}
		}

		if (project.stonecutterBuild.eval(commonMod.mc, "<26.3")) {
			// Poplar resources
			filesMatching("**/*poplar*") {
				exclude()
			}

			exclude("**/recipe/brewing/**")
			exclude("**/worldgen/feature/**")
		}

		if (project.stonecutterBuild.eval(commonMod.mc, "<1.21.1")) {
			val namespaces = listOf("friendsandfoes", "minecraft", "c", "trinkets")
			val renamedFolders = mapOf(
				"structure" to "structures",
				"loot_table" to "loot_tables",
				"recipe" to "recipes",
				"advancement" to "advancements",
				"tags/item" to "tags/items",
				"tags/block" to "tags/blocks",
				"tags/entity_type" to "tags/entity_types",
			)

			eachFile eachFile@{
				for (namespace in namespaces) {
					for ((singular, plural) in renamedFolders) {
						val prefix = "data/$namespace/$singular/"
						if (path.startsWith(prefix)) {
							path = path.replaceFirst(prefix, "data/$namespace/$plural/")
							return@eachFile
						}
					}
				}
			}

			eachFile {
				if (path.startsWith("assets/friendsandfoes/textures/models/armor/")) {
					path = path.replaceFirst("assets/friendsandfoes/textures/models/armor/", "assets/minecraft/textures/models/armor/")
				}
			}
		}

		// Moobloom textures
		if (project.stonecutterBuild.eval(commonMod.mc, ">=26.1")) {
			eachFile {
				if (path.contains("moobloom/26.1/")) {
					path = path.replace("moobloom/26.1/", "moobloom/")
				}
			}

			exclude("**/moobloom/1.21.11/**")
			exclude("**/moobloom/1.21.4/**")
		} else if (project.stonecutterBuild.eval(commonMod.mc, ">=1.21.5")) {
			eachFile {
				if (path.contains("moobloom/1.21.11/")) {
					path = path.replace("moobloom/1.21.11/", "moobloom/")
				}
			}

			exclude("**/moobloom/1.21.4/**")
			exclude("**/moobloom/26.1/**")
		} else {
			eachFile {
				if (path.contains("moobloom/1.21.4/")) {
					path = path.replace("moobloom/1.21.4/", "moobloom/")
				}
			}

			exclude("**/moobloom/1.21.11/**")
			exclude("**/moobloom/26.1/**")
		}
    }

	jar {
		exclude("accesswideners/**")
		exclude("com/faboslav/friendsandfoes/**/tests/**")
		exclude("data/friendsandfoes/test_instance/**")
		exclude("data/friendsandfoes/structure*/gametest/**")
		filesMatching("fabric.mod.json") {
			filter { line -> line.takeUnless { it.contains("com.faboslav.friendsandfoes.fabric.tests.") } }
		}
	}
}

val generateIdeaRunConfig = tasks.register("generateIdeaRunConfig") {
	doLast {
		val loader = requireNotNull(prop("loader"))
		val loaderName = requireNotNull(prop("loader_name"))
		val version = stonecutterBuild.current.version

		listOf("Client", "Server").forEach { side ->
			val taskName = "run$side"
			val runFile = rootProject.file(".idea/runConfigurations/${loaderName}_${taskName}${version}.xml")
			val text = """
				<component name="ProjectRunConfigurationManager">
				  <configuration default="false" name="Run $version $loaderName $side" type="GradleRunConfiguration" factoryName="Gradle" nameIsGenerated="false">
				    <ExternalSystemSettings>
				      <option name="executionName" />
				      <option name="externalProjectPath" value="${rootProject.projectDir.absolutePath}" />
				      <option name="externalSystemIdString" value="GRADLE" />
				      <option name="scriptParameters" value="" />
				      <option name="taskDescriptions">
				        <list />
				      </option>
				      <option name="taskNames">
				        <list>
				          <option value=":$loader:$version:$taskName" />
				        </list>
				      </option>
				      <option name="vmOptions" />
				    </ExternalSystemSettings>
				    <ExternalSystemDebugServerProcess>true</ExternalSystemDebugServerProcess>
				    <ExternalSystemReattachDebugProcess>true</ExternalSystemReattachDebugProcess>
				    <ExternalSystemDebugDisabled>false</ExternalSystemDebugDisabled>
				    <DebugAllEnabled>false</DebugAllEnabled>
				    <RunAsTest>false</RunAsTest>
				    <GradleProfilingDisabled>false</GradleProfilingDisabled>
				    <GradleCoverageDisabled>false</GradleCoverageDisabled>
				    <method v="2" />
				  </configuration>
				</component>
			""".trimIndent()

			val current = if (runFile.exists()) runFile.readText() else null
			if (current != text) {
				runFile.parentFile.mkdirs()
				Files.writeString(runFile.toPath(), text, StandardCharsets.UTF_8)

				if(side == "Server") {
					val eulaContent = """
					eula=true
					""".trimIndent()
					val eulaFile = rootProject.file("${loader}/versions/${version}/run/eula.txt")
					eulaFile.parentFile.mkdirs()
					Files.writeString(eulaFile.toPath(), eulaContent, StandardCharsets.UTF_8)
				}
			}
		}
	}
}

tasks.matching { it.name == "ideaSyncTask" || it.name == "neoForgeIdeSync" || it.name == "forgeIdeSync"}.configureEach {
	dependsOn(generateIdeaRunConfig)
}