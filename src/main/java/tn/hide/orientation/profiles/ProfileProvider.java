package tn.hide.orientation.profiles;

/** Provided interface of the Profiles component. */
public interface ProfileProvider {
    ProfileSnapshot snapshotOf(Long studentId);
    java.util.List<String> missingFields(Long studentId);
}
