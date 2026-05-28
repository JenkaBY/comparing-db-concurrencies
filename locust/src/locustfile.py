import os
import threading
import time
from itertools import count

from locust import HttpUser, SequentialTaskSet, constant, task

TRANSFERS = [
    (1, 2, 10),
    (2, 3, 10),
    (3, 4, 10),
    (4, 5, 10),
]

STRATEGY = os.getenv("STRATEGY", "pessimistic").lower()
MAX_OPTIMISTIC_RETRIES = int(os.getenv("OPTIMISTIC_CLIENT_RETRIES", "5"))
WAIT_SECONDS = float(os.getenv("WAIT_SECONDS", "0"))
OPTIMISTIC_BACKOFF_MS = int(os.getenv("OPTIMISTIC_BACKOFF_MS", "50"))

_counter_lock = threading.Lock()
_request_counter = count(1)


def next_request_data():
    with _counter_lock:
        sequence = next(_request_counter)
    from_id, to_id, amount = TRANSFERS[(sequence - 1) % len(TRANSFERS)]
    idempotency_key = f"{STRATEGY}-transfer-{sequence:08d}"
    return sequence, from_id, to_id, amount, idempotency_key


class TransferTaskSet(SequentialTaskSet):
    @task
    def transfer(self):
        _, from_id, to_id, amount, idempotency_key = next_request_data()
        attempts = MAX_OPTIMISTIC_RETRIES if STRATEGY == "optimistic" else 1

        for attempt in range(1, attempts + 1):
            with self.client.post(
                f"/api/{STRATEGY}/transfers",
                json={"fromId": from_id, "toId": to_id, "amount": str(amount)},
                headers={"Idempotency-Key": idempotency_key},
                name=f"{STRATEGY}/transfers",
                catch_response=True,
            ) as response:
                if response.status_code < 300:
                    response.success()
                    return

                if STRATEGY == "optimistic" and response.status_code == 409 and attempt < attempts:
                    response.success()
                    time.sleep((OPTIMISTIC_BACKOFF_MS * attempt) / 1000.0)
                    continue

                response.failure(f"status={response.status_code}, body={response.text}")
                return


class TransferUser(HttpUser):
    tasks = [TransferTaskSet]
    wait_time = constant(WAIT_SECONDS)

