<script setup lang="ts">
import { ref, onMounted } from 'vue'
import SockJS from 'sockjs-client/dist/sockjs'
import { Client } from '@stomp/stompjs'

const from = ref('anon')
const text = ref('')
const log = ref<string[]>([])
let client: Client | null = null

function add(msg: string) {
  log.value.push(msg)
}

function connect() {
  client = new Client({
    webSocketFactory: () => new SockJS('/ws'),
    debug: () => { },
    onConnect: () => {
      add('✅ Conectado')
      client!.subscribe('/topic/public', (m) => {
        const p = JSON.parse(m.body)
        add(`${p.from}: ${p.text}`)
      })
    },
    onStompError: (f) => add('❌ STOMP error: ' + f.headers['message']),
  })

  client.activate()
}

function send() {
  if (!client) return
  client.publish({
    destination: '/app/chat',
    body: JSON.stringify({ from: from.value, text: text.value }),
  })
  text.value = ''
}

onMounted(connect)
</script>

<template>
  <h1>Chat básico (Vue + STOMP)</h1>

  <div style="display:flex; gap:8px; margin-bottom:12px;">
    <input v-model="from" placeholder="Seu nome" />
    <input v-model="text" placeholder="Mensagem" @keyup.enter="send" />
    <button @click="send">Enviar</button>
  </div>

  <pre>{{ log.join('\n') }}</pre>
</template>
