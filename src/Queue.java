/**
 * Schlange (FIFO) nach der Dokumentation der NRW-Abiturmaterialien.
 * Eigene Nachbildung fuer dieses Beispielprojekt. Im Unterricht kann sie
 * durch die offizielle Klasse ersetzt werden (gleiche Schnittstelle).
 */
public class Queue<ContentType> {

  private class QueueNode {
    private ContentType content;
    private QueueNode next;

    QueueNode(ContentType pContent) {
      content = pContent;
      next = null;
    }
  }

  private QueueNode head;
  private QueueNode tail;

  public Queue() {
    head = null;
    tail = null;
  }

  public boolean isEmpty() {
    return head == null;
  }

  public void enqueue(ContentType pContent) {
    if (pContent != null) {
      QueueNode neu = new QueueNode(pContent);
      if (tail == null) {
        head = neu;
      } else {
        tail.next = neu;
      }
      tail = neu;
    }
  }

  public void dequeue() {
    if (!isEmpty()) {
      head = head.next;
      if (head == null) {
        tail = null;
      }
    }
  }

  public ContentType front() {
    if (isEmpty()) {
      return null;
    }
    return head.content;
  }
}
