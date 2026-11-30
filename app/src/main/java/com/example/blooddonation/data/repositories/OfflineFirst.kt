package com.example.blooddonation.data.repositories

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.launchIn

/**
 * Le coeur du "offline-first" : la base locale (Room) est la SOURCE UNIQUE DE VÉRITÉ.
 *
 * - [local]  : ce que l'écran lit. C'est TOUJOURS Room, qu'il y ait du réseau ou non.
 * - [remote] : le flux temps réel de Firestore.
 * - [saveRemote] : copie ce que Firestore envoie dans Room.
 *
 * Le chemin des données est : Firestore -> Room -> Flow -> ViewModel -> écran.
 * L'écran se met donc à jour tout seul quand Room change (flux unidirectionnel).
 *
 * Si Firestore échoue (pas de connexion), la copie est simplement ignorée :
 * l'utilisateur continue de voir les dernières données enregistrées dans Room.
 */
fun <L, R> offlineFirst(
    local: Flow<L>,
    remote: Flow<R>,
    saveRemote: suspend (R) -> Unit
): Flow<L> = channelFlow {
    // 1) En parallèle : écouter Firestore et recopier chaque mise à jour dans Room.
    //    launchIn(this) lance l'écoute dans la coroutine du flow : elle s'arrête avec lui.
    remote
        .onEach { saveRemote(it) }
        .catch { /* hors-ligne ou erreur serveur : on garde ce qu'il y a dans Room */ }
        .launchIn(this)

    // 2) Pendant ce temps : transmettre à l'écran ce que Room contient
    local.collect { send(it) }
}