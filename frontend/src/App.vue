<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import SockJS from 'sockjs-client/dist/sockjs'
import { Client, type StompSubscription } from '@stomp/stompjs'

const username = ref<string | null>(null)

const loginUser = ref('felipe')
const loginPass = ref('123')

const roomId = ref('geral')
const text = ref('')
const log = ref<string[]>([])

let client: Client | null = null
let sub: StompSubscription | null = null
let currentRoom: string | null = null

function add(msg: string) {
  log.value.push(msg)
}

async function fetchMe() {
  const r = await fetch('/api/me', { credentials: 'include' })
  if (!r.ok) return null
  const data = await r.json()
  return data.username as string
}

async function doLogin() {
  const body = new URLSearchParams()
  body.set('username', loginUser.value)
  body.set('password', loginPass.value)

  const r = await fetch('/login', {
    method: 'POST',
    body,
    credentials: 'include',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    redirect: 'manual',
  })

  // Spring pode responder 302 (redirect) ou 200 dependendo do fluxo;
  // com redirect manual, 302 vem como "opaqueredirect" em alguns casos.
  username.value = await fetchMe()
  if (!username.value) add('❌ Login falhou')
  else {
    add(`✅ Logado como ${username.value}`)
    connect()
  }
}

function topicFor(room: string) {
  return `/topic/room/${room}`
}
function destinationFor(room: string) {
  return `/app/room/${room}/chat`
}

function connect() {
  client = new Client({
    webSocketFactory: () => new SockJS('/ws'),
    debug: () => {},
    onConnect: () => {
      add('🔌 WS conectado')
      joinRoom(roomId.value)
    },
  })
  client.activate()
}

function joinRoom(nextRoom: string) {
  if (!client || !client.connected) return

  sub?.unsubscribe()
  sub = null

  currentRoom = nextRoom
  log.value = []

  sub = client.subscribe(topicFor(nextRoom), (m) => {
    const p = JSON.parse(m.body)
    add(`${p.from}: ${p.text}`)
  })

  add(`🏠 Sala: ${nextRoom}`)
}

function send() {
  if (!client || !client.connected || !currentRoom) return
  client.publish({
    destination: destinationFor(currentRoom),
    body: JSON.stringify({ from: 'ignored', text: text.value }),
  })
  text.value = ''
}

async function init() {
  username.value = await fetchMe()
  if (username.value) connect()
}
onMounted(init)

onBeforeUnmount(() => {
  sub?.unsubscribe()
  client?.deactivate()
})
</script>

<template>
  <div v-if="!username">
    <h1>Login</h1>
    <div style="display:flex; gap:8px; margin-bottom:12px;">
      <input v-model="loginUser" placeholder="username (felipe/ana)" />
      <input v-model="loginPass" type="password" placeholder="password (123)" />
      <button @click="doLogin">Entrar</button>
    </div>
    <pre>{{ log.join('\n') }}</pre>
  </div>

  <div v-else>
    <h1>Chat com salas (logado como {{ username }})</h1>

    <div style="display:flex; gap:8px; margin-bottom:12px; flex-wrap:wrap;">
      <input v-model="roomId" placeholder="Sala" />
      <button @click="joinRoom(roomId)">Entrar na sala</button>
    </div>

    <div style="display:flex; gap:8px; margin-bottom:12px;">
      <input v-model="text" placeholder="Mensagem" @keyup.enter="send" />
      <button @click="send">Enviar</button>
    </div>

    <pre>{{ log.join('\n') }}</pre>
  </div>
</template>
