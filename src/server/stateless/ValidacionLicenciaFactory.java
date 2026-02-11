package stateless;

public class ValidacionLicenciaFactory {

    public static ValidacionLicencia factory(String articuloLicencia) {
        try {
            Class<?> cls = (Class<?>) Class.forName("stateless.Validacion" + articuloLicencia);
            return (ValidacionLicencia) cls.getConstructor().newInstance();

        } catch (Exception ex) {
            return null;
        }

    }

}
