# Kafka Email Service

Apache Kafka를 활용한 비동기 이메일 발송 시스템입니다.  
Producer-Consumer 패턴을 적용하여 대량 이메일 발송 시 시스템 부하를 분산하고, 메시지 유실 없이 안정적인 처리를 보장합니다.

## 🏗️ 아키텍처

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│                 │     │                 │     │                 │
│  Email Producer │────▶│  Apache Kafka   │────▶│ Email Consumer  │
│   (REST API)    │     │  (email.send)   │     │  (Listener)     │
│                 │     │                 │     │                 │
└─────────────────┘     └─────────────────┘     └─────────────────┘
        │                                               │
        │ POST /api/emails                              │
        │                                               ▼
        │                                    ┌─────────────────┐
        │                                    │  Retry (5회)    │
        │                                    │       ↓         │
        │                                    │  DLT 처리       │
        │                                    └─────────────────┘
```

### 주요 흐름
1. **Producer**: REST API로 이메일 요청 수신 → Kafka 토픽(`email.send`)에 메시지 발행
2. **Kafka**: 메시지 브로커로서 Producer와 Consumer 사이의 비동기 통신 담당
3. **Consumer**: 토픽 구독 → 메시지 수신 → 이메일 발송 처리

## ✨ 주요 기능

| 기능 | 설명 |
|------|------|
| **비동기 처리** | Kafka를 통한 메시지 큐잉으로 API 응답 지연 없이 처리 |
| **자동 재시도** | `@RetryableTopic`으로 실패 시 최대 5회 자동 재시도 |
| **DLT 처리** | 재시도 실패 메시지는 Dead Letter Topic으로 이동하여 별도 관리 |
| **확장성** | Consumer 인스턴스 추가로 수평 확장 가능 |

## 🛠️ 기술 스택

- **Java 17**
- **Spring Boot 4.0**
- **Spring Kafka**
- **Apache Kafka**
- **Gradle**

## 📁 프로젝트 구조

```
kafka-email-service/
├── email-send-producer/     # 이메일 발송 요청 API (Producer)
│   └── src/main/java/.../
│       ├── EmailController.java      # REST API 엔드포인트
│       ├── EmailService.java         # Kafka 메시지 발행
│       ├── EmailSendMessage.java     # 메시지 DTO
│       └── SendEmailRequestDto.java  # 요청 DTO
│
├── email-send-consumer/     # 이메일 발송 처리 (Consumer)
│   └── src/main/java/.../
│       ├── EmailSendConsumer.java    # Kafka 리스너
│       └── EmailSendMessage.java     # 메시지 DTO
│
└── README.md
```

## 🚀 실행 방법

### 1. Kafka 실행

Docker Compose 사용:
```bash
# docker-compose.yml 생성 후
docker-compose up -d
```

또는 로컬 Kafka 설치 후:
```bash
# Zookeeper 실행
bin/zookeeper-server-start.sh config/zookeeper.properties

# Kafka 실행
bin/kafka-server-start.sh config/server.properties
```

### 2. 토픽 생성

```bash
bin/kafka-topics.sh --create --topic email.send --bootstrap-server localhost:9092
```

### 3. Producer 실행

```bash
cd email-send-producer
./gradlew bootRun
```

### 4. Consumer 실행

```bash
cd email-send-consumer
./gradlew bootRun
```

### 5. API 테스트

```bash
curl -X POST http://localhost:8080/api/emails \
  -H "Content-Type: application/json" \
  -d '{
    "from": "sender@example.com",
    "to": "receiver@example.com",
    "subject": "테스트 이메일",
    "body": "Kafka를 통한 이메일 발송 테스트입니다."
  }'
```

## ⚙️ 환경 설정

`application.yaml`에서 Kafka 서버 주소 설정:

```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
```

환경변수로 설정:
```bash
export KAFKA_BOOTSTRAP_SERVERS=your-kafka-server:9092
```

## ☁️ AWS 배포 경험

### 인프라 구성
- **EC2**: Producer/Consumer 애플리케이션 배포
- **Kafka**: EC2 인스턴스에 Apache Kafka 클러스터 구성

### 배포 아키텍처
```
┌─────────────────────────────────────────────────────────┐
│                        AWS VPC                          │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │
│  │   EC2       │  │   EC2       │  │   EC2       │     │
│  │  Producer   │──│   Kafka     │──│  Consumer   │     │
│  │  (8080)     │  │  (9092)     │  │  (random)   │     │
│  └─────────────┘  └─────────────┘  └─────────────┘     │
└─────────────────────────────────────────────────────────┘
```

### 배포 시 고려사항
- Security Group에서 Kafka 포트(9092) 인바운드 규칙 설정
- Producer/Consumer 간 네트워크 통신 확인
- Kafka `advertised.listeners` 설정으로 외부 접근 허용

## 📝 학습 포인트

1. **Kafka Producer-Consumer 패턴**: 메시지 큐를 활용한 비동기 처리 구현
2. **Spring Kafka 통합**: `KafkaTemplate`, `@KafkaListener` 활용
3. **재시도 전략**: `@RetryableTopic`을 통한 장애 대응
4. **DLT(Dead Letter Topic)**: 처리 실패 메시지 관리 전략
5. **AWS 배포**: EC2 기반 분산 시스템 구성 경험

## 🔜 향후 개선 사항

- [ ] 실제 이메일 발송 연동 (AWS SES, SMTP)
- [ ] Kafka 클러스터 구성 (고가용성)
- [ ] 모니터링 대시보드 구축 (Kafka UI)
- [ ] 단위/통합 테스트 코드 추가

## 📄 License

MIT License
