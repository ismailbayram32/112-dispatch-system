import { Client } from '@stomp/stompjs';

let client = null;

export function connectWebSocket(handlers) {
  client = new Client({
    brokerURL: import.meta.env.VITE_WS_URL || 'ws://localhost:8080/ws/websocket',
    reconnectDelay: 5000,
    onConnect: () => {
      client.subscribe('/topic/incidents', (msg) => {
        handlers.onIncident?.(JSON.parse(msg.body));
      });
      client.subscribe('/topic/teams', (msg) => {
        handlers.onTeam?.(JSON.parse(msg.body));
      });
      client.subscribe('/topic/dispatch', (msg) => {
        handlers.onDispatch?.(JSON.parse(msg.body));
      });
      client.subscribe('/topic/facilities', (msg) => {
        handlers.onFacility?.(JSON.parse(msg.body));
      });
      client.subscribe('/topic/routes', (msg) => {
        handlers.onRoute?.(JSON.parse(msg.body));
      });
    },
    onStompError: (frame) => {
      console.warn('WebSocket bağlantı hatası:', frame);
    },
  });
  client.activate();
  return client;
}

export function disconnectWebSocket() {
  client?.deactivate();
}
