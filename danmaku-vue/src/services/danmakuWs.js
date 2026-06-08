class DanmakuWebSocket {
  constructor() {
    this.ws = null
    this.handlers = {}
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 5
    this.reconnectDelay = 3000
  }

  connect(videoId, token) {
    if (this.ws && (this.ws.readyState === WebSocket.OPEN || this.ws.readyState === WebSocket.CONNECTING)) {
      return
    }

    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = window.location.host
    const wsUrl = `${protocol}//${host}/ws/danmaku/${videoId}?token=${token}`

    this.ws = new WebSocket(wsUrl)

    this.ws.onopen = () => {
      this.reconnectAttempts = 0
      this._emit('open')
    }

    this.ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        const eventType = data.type ? data.type.toLowerCase() : null
        if (eventType && this.handlers[eventType]) {
          this.handlers[eventType].forEach((handler) => handler(data.data !== undefined ? data.data : data))
        }
      } catch {}
    }

    this.ws.onclose = () => {
      this._emit('close')
      this._tryReconnect(videoId, token)
    }

    this.ws.onerror = () => {}
  }

  on(event, handler) {
    if (!this.handlers[event]) {
      this.handlers[event] = []
    }
    this.handlers[event].push(handler)
  }

  off(event, handler) {
    if (!this.handlers[event]) return
    this.handlers[event] = this.handlers[event].filter((h) => h !== handler)
  }

  _emit(event, data) {
    if (this.handlers[event]) {
      this.handlers[event].forEach((handler) => handler(data))
    }
  }

  send(content, color, position, timePoint, speed, fontSize) {
    if (!this.ws || this.ws.readyState !== WebSocket.OPEN) return
    this.ws.send(
      JSON.stringify({
        type: 'SEND',
        content,
        color,
        position,
        timePoint,
        speed,
        fontSize
      })
    )
  }

  close() {
    this.reconnectAttempts = this.maxReconnectAttempts
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    this.handlers = {}
  }

  _tryReconnect(videoId, token) {
    if (this.reconnectAttempts >= this.maxReconnectAttempts) return
    this.reconnectAttempts++
    setTimeout(() => {
      this.connect(videoId, token)
    }, this.reconnectDelay * this.reconnectAttempts)
  }
}

export default new DanmakuWebSocket()
