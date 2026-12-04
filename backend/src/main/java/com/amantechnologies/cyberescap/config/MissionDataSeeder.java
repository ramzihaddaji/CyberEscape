package com.amantechnologies.cyberescap.config;

import com.amantechnologies.cyberescap.entity.Challenge;
import com.amantechnologies.cyberescap.entity.Mission;
import com.amantechnologies.cyberescap.repository.ChallengeRepository;
import com.amantechnologies.cyberescap.repository.MissionRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class MissionDataSeeder implements ApplicationRunner {

	private final ChallengeRepository challengeRepository;
	private final MissionRepository missionRepository;

	public MissionDataSeeder(ChallengeRepository challengeRepository, MissionRepository missionRepository) {
		this.challengeRepository = challengeRepository;
		this.missionRepository = missionRepository;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		seedMission(
				new Mission(
						"Web Security: The Vulnerable Gateway",
						"Le portail NEXUS a ete exploite. Analysez le code du point de connexion et identifiez la correction qui bloque l'injection.",
						"WEB SECURITY",
						"EASY",
						1),
				"SQL Injection",
				"Une requete de connexion vulnerable a ete retrouvee sur le portail NEXUS.",
				"""
						<?php
						$user = $_GET['username'];
						$sql = "SELECT * FROM users WHERE username = '$user'";
						$result = mysqli_query($connection, $sql);
						?>

						Quel mecanisme doit remplacer la concatenation de la valeur utilisateur dans la requete SQL ? Saisissez son nom anglais en deux mots.
						""",
				"prepared statement",
				"Les requetes preparees separent le code SQL des donnees fournies par l'utilisateur.",
				100,
				"Ne construisez pas la requete en concatenant username. Avec PDO, preparez la requete puis liez un parametre.");

		seedMission(
				new Mission(
						"Cryptography: The Blackout Signal",
						"Une note chiffree a ete interceptee depuis la passerelle compromise. Le mot obtenu doit permettre de reconnaitre le signal utilise pendant l'attaque.",
						"CRYPTOGRAPHY",
						"MEDIUM",
						2),
				"Caesar Cipher",
				"Le message de l'intrus est chiffre par un decalage de Cesar.",
				"""
						SIGNAL NEXUS — CESAR +3
						EODFNRXW-7

						Les lettres du message ont ete decalees de trois rangs vers l'avant. Decalez-les de trois rangs vers l'arriere et soumettez le code obtenu. Les chiffres et le tiret ne changent pas.
						""",
				"BLACKOUT-7",
				"Pour dechiffrer, reculez chaque lettre de trois positions dans l'alphabet; apres A, continuez a partir de X.",
				100,
				"Le decalage indique le sens du chiffrement. Pour retrouver le texte clair, appliquez le decalage inverse.");

		seedMission(
				new Mission(
						"Digital Forensics: Trace the Intrusion",
						"Les journaux du serveur NEXUS confirment l'acces a la passerelle apres l'alerte du portail. Retrouvez l'adresse source a investiguer.",
						"DIGITAL FORENSICS",
						"MEDIUM",
						3),
				"Authentication Log Review",
				"Les evenements ci-dessous sont une simulation pedagogique; les adresses sont reservees a la documentation (RFC 5737).",
				"""
						2026-12-03 02:14:02 sshd: Failed password for root from 203.0.113.77
						2026-12-03 02:14:08 sshd: Failed password for deploy from 203.0.113.77
						2026-12-03 02:14:31 sshd: Accepted password for deploy from 203.0.113.77
						2026-12-03 02:15:07 sudo: deploy executed /usr/bin/cat /var/www/.env
						2026-12-03 02:17:10 sshd: Accepted publickey for admin from 192.0.2.10

						Quelle adresse IP apparait dans les echecs d'authentification puis dans la connexion reussie du compte deploy ? Saisissez uniquement l'adresse.
						""",
				"203.0.113.77",
				"Comparez l'adresse source des echecs et celle de la connexion deploy reussie; l'adresse admin est differente.",
				100,
				"L'adresse suspecte est presente sur les trois premieres lignes, avant l'acces au fichier .env.");
	}

	private void seedMission(
			Mission missionTemplate,
			String challengeTitle,
			String challengeDescription,
			String question,
			String expectedAnswer,
			String explanation,
			int points,
			String hint) {
		Mission mission = missionRepository.findByOrderIndex(missionTemplate.getOrderIndex())
				.orElseGet(() -> missionRepository.save(missionTemplate));
		if (!challengeRepository.existsByMission_Id(mission.getId())) {
			challengeRepository.save(new Challenge(
					challengeTitle,
					challengeDescription,
					question,
					expectedAnswer,
					explanation,
					points,
					hint,
					mission));
		}
	}
}
