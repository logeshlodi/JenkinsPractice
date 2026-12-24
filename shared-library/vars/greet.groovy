// A custom step: greet name: 'Logesh'  or  greet()
// call() is what runs when a pipeline uses the file name as a step.
def call(Map config = [:]) {
    String name = config.name ?: 'Jenkins learner'
    echo "Hello, ${name}! Greetings from the practice-library shared library."
}
