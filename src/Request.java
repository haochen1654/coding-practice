package src;

public class Request {
  String ip;
  String country;
  long timestamp;

  public Request(String ip, String country, long timestamp) {
    this.ip = ip;
    this.country = country;
    this.timestamp = timestamp;
  }

  public String get(String field) {
    switch (field) {
    case "ip":
      return ip;
    case "country":
      return country;
    default:
      return null;
    }
  }
}
